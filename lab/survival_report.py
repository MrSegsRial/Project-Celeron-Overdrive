"""Process Java 8 Parallel GC logs and fixture observations. No external packages."""
import json, re, math, statistics as st, sys
from pathlib import Path

def stats(samples):
    if not samples: return None
    s=sorted(samples)
    return dict(mean=st.mean(s),maximum=s[-1],**{'p'+str(k):s[math.ceil(len(s)*k/100)-1] for k in (50,95,99)})

def gc_report(path):
    pauses=[]
    timestamps=[]
    after_full=[]
    after=[]
    before=[]
    for line in path.read_text().splitlines():
        if not re.match(r'^\d+\.\d+: \[(Full )?GC ',line): continue
        m=re.search(r'\] (\d+)K->(\d+)K\((\d+)K\), .*?([0-9]+\.[0-9]+) secs\]',line)
        if not m: raise ValueError(line)
        timestamps.append(float(line.split(":")[0]))
        pauses.append(float(m[4])*1000)
        before.append(int(m[1])*1024)
        after.append(int(m[2])*1024)
        if '[Full GC' in line: after_full.append(after[-1])
    span=timestamps[-1]-timestamps[0] if timestamps else 0
    return dict(eventsPerSecond=(len(timestamps)-1)/span if span else None,
                count=len(pauses),totalMs=sum(pauses),pauseMs=stats(pauses),
                peakBeforeGcBytes=max(before,default=None),lastAfterGcBytes=after[-1] if after else None,
                lastAfterFullGcBytes=after_full[-1] if after_full else None)

def summarize(directory):
    baseline=None
    result={}
    builds={}
    for f in sorted(directory.glob('[ABC][0-9]*.json')):
        data=json.loads(f.read_text())
        key=f.stem
        mods=dict(data['mods'])
        version=mods.pop('celeronoverdrive',None)
        if version!={'A':None,'B':'0.0.3','C':'0.0.4'}[key[0]] or mods['forge']!='14.23.5.2859':
            raise ValueError('unexpected versions '+key)
        jars={n:h for n,h in data['jars'].items() if not n.startswith('celeronoverdrive-')}
        if version:
            artifact=data['jars']['celeronoverdrive-'+version+'.jar']
            if builds.setdefault(version,artifact)!=artifact: raise ValueError('different builds '+key)
        layout=[mods,jars,data['flags']]
        r=dict(startupMs=data['startupMs'],peakRssBytes=data['peakRssBytes'],gc=gc_report(f.with_suffix('.gc')),
               cascadeWarnings=data['cascadeWarnings'])
        if 'framesNs' in data:
            times=data['framesNs']
            layout.extend([data['xyz'],data['yawPitch'],len(times),data['tiles'],data['entities']])
            if data['clientBytes']<0: raise ValueError('client allocation unavailable')
            r.update(worldReadyMs=data['worldReadyMs'],entities=data['entities'],tiles=data['tiles'],
                     framesOver50ms=sum(x>50_000_000 for x in times),
                     fps=len(times)*1e9/sum(times),frameMs=stats([x/1e6 for x in times]),
                     clientBytesPerSecond=data['clientBytes']*1e9/sum(times),
                     peakHeapBytes=data['peakFrameHeap'],peakCommittedBytes=data['peakFrameCommitted'])
        else:
            checks=('lanes','age','active','ingots','transfers','coal','stateHash','lightHash','tiles','loadedEntities')
            layout.extend([data['origin'],data['warmupTicksPerSize'],
                           [[len(w['tickNs'])]+[w[k] for k in checks] for w in data['windows']]])
            r.update(chunks=data['startupChunks'],startupChunkLoadsPerSecond=data['startupChunkLoadsPerSecond'],
                     peakHeapBytes=data['windows'][-1]['peakTickHeap'],
                     peakCommittedBytes=data['windows'][-1]['peakTickCommitted'],stages={})
            for size in (100,500,1000):
                ws=[w for w in data['windows'] if w['lanes']==size]
                if not all(w['active']==size for w in ws): raise ValueError('idle lanes')
                ts=[x/1e6 for w in ws for x in w['tickNs']]
                amounts=[x for w in ws for x in w['serverThreadBytes']]
                if min(amounts)<0: raise ValueError('no allocation counters')
                tps=sum(len(w['tickNs'])-1 for w in ws)/sum((len(w['tickNs'])-1)/w['tps'] for w in ws)
                r['stages'][str(size)]=dict(mspt=stats(ts),tps=tps,bytesPerTick=st.mean(amounts),
                                           bytesPerSecond=st.mean(amounts)*tps)
        if baseline is None: baseline=layout
        if layout!=baseline: raise ValueError('inconsistent settings or state in '+key)
        result[key]=r
    if not result: raise ValueError('no data')
    return result

if __name__=='__main__':
    print(json.dumps(summarize(Path(sys.argv[1])),indent=2))
