"""Compare lab matrices or two WATCHDOG exports. No external dependencies."""
import argparse
from collections import defaultdict
from pathlib import Path
from statistics import mean
from math import ceil
import json

def describe(values):
    if not values:
        return None
    ordered = sorted(values)
    return dict(mean=mean(values), **{'p'+str(p):ordered[ceil(p*len(values)/100)-1] for p in (50,95,99)})

def matrix(directory):
    rows = []
    references = {}
    configs = {}
    for file in sorted(directory.glob('*.json')):
        d = json.loads(file.read_text())
        if not isinstance(d,dict) or 'windows' not in d:
            continue
        variant = d['variant']
        case,heap = variant.split('-')
        mods = dict(d['mods'])
        version = mods.pop('celeronoverdrive',None)
        assert version == (None if case=='A' else '0.0.1' if case=='C' else '0.0.2' if case=='D' else '0.0.3'), file
        layout = (d['origin'], mods, d['java'], d['warmupTicksPerSize'], [(w['lanes'],len(w['tickNs'])) for w in d['windows']])
        if configs.setdefault(heap,layout) != layout:
            raise ValueError('Different workload in '+file.name)
        groups = defaultdict(list)
        for i,w in enumerate(d['windows']):
            assert w['active']==w['lanes'] and len(w['serverThreadBytes']) == len(w['tickNs'])
            stats = {k:w.get(k) for k in ('lanes','active','ingots','coal','transfers','stateHash',
                'mekanismIngots','mekanismStoredJ','mekanismState','tiles','loadedEntities','lightHash','gtStoredEU','gtOutput','aePowered','aeInputRemaining','aeCell')}
            if references.setdefault((heap,i),stats)!=stats:
                raise ValueError('Different machine state in '+file.name+' window '+str(i))
            groups[w['lanes']].append(w)
        for n,windows in groups.items():
            ns = [v for w in windows for v in w['tickNs']]
            allocated = [v for w in windows for v in w['serverThreadBytes']]
            if min(allocated)<0: raise ValueError('Thread allocation counters unavailable')
            rate = sum(len(w['tickNs'])-1 for w in windows)/sum((len(w['tickNs'])-1)/w['tps'] for w in windows)
            rows.append(dict(variant=variant, lanes=n, ticks=len(ns), windows=len(windows),
                mspt=describe([t/1e6 for t in ns]), tps=rate, serverBytesPerTick=mean(allocated),
                serverBytesPerSecond=mean(allocated)*rate, gcMs=sum(w['gcMs'] for w in windows),
                gcCount=sum(w['gcCount'] for w in windows), heapEnd=windows[-1]['heapUsed'],
                startupMs=d['startupMs'], lastIngots=windows[-1]['ingots'], lastTransfers=windows[-1]['transfers']))
    for r in rows:
        for reference in ('A','B','C','D','E','F'):
            baseline = next((v for v in rows if v['lanes']==r['lanes'] and
                v['variant']==reference+r['variant'][1:]),None)
            if baseline:
                r['percentChangeVs'+reference] = {
                    'meanMspt':100*(r['mspt']['mean']/baseline['mspt']['mean']-1),
                    'bytesPerTick':100*(r['serverBytesPerTick']/baseline['serverBytesPerTick']-1)}
    if not rows: raise ValueError('No lab observations')
    return rows

def compare(a,b):
    rows = {}
    for name in ['averageFps','averageTps','gcCountDelta','gcMillisDelta','serverAllocatedBytesPerSecond',
                 'clientAllocatedBytesPerSecond','processRssEndBytes'] + [
                 t+'.'+q for t in ('frameIntervals','serverTickDurations') for q in ('meanMs','p50Ms','p95Ms','p99Ms')]:
        def value(d):
            for key in name.split('.'):
                d = (d or {}).get(key)
            return d
        x,y = value(a),value(b)
        rows[name] = dict(before=x,after=y,changePercent=None if x in (None,0) or y is None else (y/x-1)*100)
    return dict(checkBeforeComparing={k:[a.get(k),b.get(k)] for k in
        ('elapsedSeconds','worldStart','worldEnd','profile','java','forge','stackSamplingRequested')}, metrics=rows)

if __name__ == '__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('first',type=Path)
    parser.add_argument('second',type=Path,nargs='?')
    args=parser.parse_args()
    print(json.dumps(matrix(args.first) if args.second is None else
          compare(json.loads(args.first.read_text()),json.loads(args.second.read_text())),indent=2))
