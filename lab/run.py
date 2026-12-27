"""Launch isolated dedicated servers using an existing Forge installation."""
import argparse, json, shutil, subprocess, tempfile
from pathlib import Path
p = argparse.ArgumentParser()
p.add_argument('server', type=Path, help='Forge installation with your accepted eula.txt')
p.add_argument('old', type=Path, help='0.0.1 release jar')
p.add_argument('results', type=Path)
p.add_argument('--cases', default='ABCDEFGH')
p.add_argument('--reclamation',type=Path,help='0.0.2 jar for D')
p.add_argument('--heaps', default='1536,2048')
p.add_argument('--extra', nargs='*', type=Path, default=[])
p.add_argument('--reload', action='store_true', help='restart and validate Mekanism inventories and energy')
p.add_argument('--setting', action='append', default=[])
p.add_argument('--tech', action='store_true')
p.add_argument('--jvm', action='append', default=[])
p.add_argument('--port',type=int,default=25569)
a = p.parse_args()
if a.reload and not a.tech: p.error('--reload requires --tech')
root = Path(__file__).resolve().parents[1]
a.results.mkdir(parents=True, exist_ok=True)
server = a.server.resolve()
assert 'eula=true' in (server/'eula.txt').read_text().splitlines(), 'Accept the Minecraft EULA in your test installation first'
forge = 'forge-1.12.2-14.23.5.2860-universal.jar'
for heap in a.heaps.split(','):
    for case in a.cases:
        profile = dict(A='SAFE', B='SAFE', C='SAFE', D='SAFE', E='SAFE', F='BALANCED', G='OVERDRIVE', H='OVERDRIVE', I='BALANCED', J='BALANCED', K='SAFE', L='SAFE')[case]
        overrides = {'H':['patch.spectre.water_motes=true'], 'I':['patch.chronos.equipment=false'],
                     'J':['patch.void.facing_vector=false'], 'K':['patch.void.raw_light=false'],
                     'L':['patch.void.light_removal=false']}.get(case,[])
        if case=='D' and not a.reclamation: p.error('D needs --reclamation')
        key = case+'-'+heap
        out = a.results/(key+'.json')
        if out.exists(): raise FileExistsError(out)
        with tempfile.TemporaryDirectory(dir=a.results) as tmp:
            d = Path(tmp)
            for f in [forge,'minecraft_server.1.12.2.jar','libraries']:
                (d/f).symlink_to((server/f).resolve())
            shutil.copy(server/'eula.txt',d)
            (d/'LAB_ONLY').touch()
            (d/'mods').mkdir()
            (d/'config').mkdir()
            (d/'config/celeronoverdrive.properties').write_text('profile='+profile+'\npatches='+str(case!='B').lower()+'\n'+'\n'.join(overrides+a.setting)+'\n')
            (d/'server.properties').write_text(f"""server-ip=127.0.0.1
server-port={a.port}
level-type=FLAT
level-seed=731081
level-name=lab
generate-structures=false
view-distance=3
spawn-animals=false
spawn-monsters=false
spawn-npcs=false
online-mode=true
""")
            mods = [root/'build/lab/observer.jar'] + a.extra
            if case != 'A':
                mods.append(a.old if case=='C' else a.reclamation if case=='D' else root/'build/libs/celeronoverdrive-0.0.3.jar')
            for jar in mods: shutil.copy(jar, d/'mods')
            cmd = ['java','-Xms512m','-Xmx'+heap+'m','-XX:ActiveProcessorCount=2',
                   '-Dterminal.jline=false','-Dterminal.ansi=false','-Dfml.disableVersionCheck=true',
                   '-Dlab.disposable=true','-Dlab.variant='+key,'-Dlab.tech='+str(a.tech).lower(),
                   *a.jvm,'-jar',forge,'nogui']
            print(key, flush=True)
            with (a.results/(key+'.log')).open('w') as log:
                result = subprocess.run(cmd,cwd=d,stdout=log,stderr=subprocess.STDOUT,stdin=subprocess.DEVNULL,timeout=360)
            if result.returncode or not (d/'lab.json').exists():
                raise RuntimeError('Check '+key+'.log')
            data=json.loads((d/'lab.json').read_text())
            data['settings'] = (d/'config/celeronoverdrive.properties').read_text().splitlines()
            data['jvmArguments'] = cmd[1:cmd.index('-jar')]
            data['patchLog'] = [line.split(']: ')[-1] for line in (a.results/(key+'.log')).read_text().splitlines()
                                if '[celeronoverdrive]:' in line and any(' '+s+' ' in line
                                for s in ('APPLIED','DISABLED','SKIPPED','FAILED'))]
            (a.results/(key+".candidate")).write_text(json.dumps(data))
            assert all(w['active']==w['lanes'] for w in data['windows'])
            if a.reload:
                before=json.loads((d/'save.json').read_text())
                data['beforeSave']=before
                cmd.insert(1,'-Dlab.reload=true')
                cmd.insert(1,'-Dlab.saveAge='+str(before['age']))
                with (a.results/(key+'-reload.log')).open('w') as log:
                    subprocess.run(cmd,cwd=d,stdout=log,stderr=subprocess.STDOUT,
                                   stdin=subprocess.DEVNULL,timeout=360,check=True)
                saved=json.loads((d/'reload.json').read_text())
                if before != saved: raise ValueError('reload mismatch')
                data['reloaded']=saved
                (a.results/(key+".candidate")).write_text(json.dumps(data))
            (a.results/(key+".candidate")).rename(out)
