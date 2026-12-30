"""Fresh JVMs and disposable loopback worlds, exact supplied JARs only."""
from pathlib import Path
from tempfile import TemporaryDirectory
import argparse, hashlib, json, shutil, subprocess, time, re

root = Path(__file__).resolve().parents[1]
forge = 'forge-1.12.2-14.23.5.2859-universal.jar'
flags = ['-Xms512m','-Xmx2048m','-XX:ActiveProcessorCount=2','-XX:TieredStopAtLevel=1',
         '-XX:+UseParallelGC','-Xloggc:gc.log','-XX:+PrintGCDetails','-XX:+PrintGCTimeStamps',
         '-Dfml.disableVersionCheck=true','-Dterminal.jline=false','-Dterminal.ansi=false']
def run(cmd, d, out, key):
    rss = 0
    with (out/(key+'.log')).open('w') as log:
        proc = subprocess.Popen(cmd,cwd=d,stdout=log,stderr=subprocess.STDOUT,stdin=subprocess.DEVNULL)
        start=time.monotonic()
        try:
            while proc.poll() is None:
                if time.monotonic()-start>600: raise TimeoutError(key)
                try:
                    match=re.search(r'VmHWM:\s+(\d+)',Path('/proc',str(proc.pid),'status').read_text())
                    if match: rss=max(rss,int(match[1])*1024)
                except OSError: pass
                time.sleep(.5)
        finally:
            if proc.poll() is None:
                proc.kill()
                proc.wait()
            if (d/'gc.log').exists(): shutil.copy(d/'gc.log',out/(key+'.gc'))
    if proc.returncode or not (d/'lab.json').exists(): raise RuntimeError('Inspect '+key+'.log')
    data=json.loads((d/'lab.json').read_text())
    data['peakRssBytes']=rss or None
    data['flags']=flags
    data['jars']={f.name:hashlib.sha256(f.read_bytes()).hexdigest() for f in sorted((d/'mods').glob('*.jar'))}
    lines=(out/(key+'.log')).read_text(errors='replace').splitlines()
    data['patchLog']=[s.split(']: ')[-1] for s in lines if 'celeronoverdrive' in s.lower()
                      and re.search(' (APPLIED|SKIPPED|FAILED|DISABLED) ',s)]
    data['cascadeWarnings']=sum('cascading worldgen' in s.lower() for s in lines)
    (out/(key+'.json')).write_text(json.dumps(data,indent=2)+'\n')

def main():
    p=argparse.ArgumentParser()
    for name in ('installation','pack','phantom','output'): p.add_argument(name,type=Path)
    p.add_argument('--cases', default='ABC')
    p.add_argument('--trial',type=int,default=1)
    p.add_argument('--client',action='store_true')
    p.add_argument('--survey',action='store_true',help='separate local profiling run with scene and JFR')
    a=p.parse_args()
    if a.survey and (not a.client or a.cases!='C'):
        p.error('--survey requires --client --cases C')
    out=a.output.resolve()
    out.mkdir(exist_ok=True,parents=True)
    src=a.installation.resolve()
    for case in a.cases:
        key=case+str(a.trial)
        if (out/(key+'.json')).exists(): raise FileExistsError(key)
        print(key,flush=True)
        with TemporaryDirectory(dir=out) as tmp:
            d=Path(tmp)
            (d/'LAB_ONLY').touch()
            (d/'mods').mkdir()
            (d/'config').mkdir()
            (d/'config/celeronoverdrive.properties').write_text('profile=SAFE\n')
            jars=list(a.pack.glob('*.jar'))
            if not jars or any(re.search('galacticraft|enderio|endercore|mekanism|celeronoverdrive',j.name,re.I) for j in jars):
                raise ValueError('Use a clean filtered pack')
            if case=='B': jars.append(a.phantom)
            elif case=='C': jars.append(root/'build/libs/celeronoverdrive-0.0.4.jar')
            elif case!='A': raise ValueError(case)
            if a.survey:
                key='survey'+str(a.trial)
                if (out/(key+'.json')).exists(): raise FileExistsError(key)
                jars.append(root/'build/lab/survey.jar')
                (d/'config/celeronoverdrive.properties').write_text(
                    'profile=OVERDRIVE\nheapWatch=true\nrenderDiagnostics=true\nextendedProfiling=true\npatch.spectre.water_motes=true\n')
            if a.client:
                from client_run import client
                cmd=client(src,d,flags,jars)
                if a.survey:
                    cmd.insert(1,'-XX:StartFlightRecording=settings=profile,dumponexit=true,filename='+str(out/(key+'.jfr')))
            else:
                for f in [forge,'minecraft_server.1.12.2.jar','libraries']: (d/f).symlink_to((src/f).resolve())
                if 'eula=true' not in (src/'eula.txt').read_text().splitlines(): raise ValueError('Accepted EULA required')
                shutil.copy(src/'eula.txt',d)
                jars.append(root/'build/lab/observer.jar')
                (d/'server.properties').write_text('server-ip=127.0.0.1\nserver-port=25569\nlevel-type=FLAT\nlevel-seed=731081\nlevel-name=lab\ngenerate-structures=false\nview-distance=8\nspawn-animals=false\nspawn-monsters=false\nspawn-npcs=false\nonline-mode=true\n')
                cmd=['java',*flags,'-Dlab.disposable=true','-Dlab.variant='+key,'-Dlab.warm=20','-Dlab.length=25','-jar',forge,'nogui']
            for f in jars: shutil.copy(f,d/'mods')
            run(cmd,d,out,key)
            if a.survey:
                watchdog,=(d/'celeronoverdrive').glob('watchdog-*.json')
                shutil.copy(watchdog,out/(key+'-watchdog.json'))
if __name__=='__main__': main()
