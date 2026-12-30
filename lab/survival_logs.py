"""Extract a small set of reproducible observations from the launcher's stdout."""
from collections import Counter
from pathlib import Path
import json, re, sys

patch=re.compile(r'((?:void|chronos|spectre|forgeheart)\.\w+ (?:APPLIED|SKIPPED|DISABLED|FAILED) .*)$')
cascade=re.compile(r"HBM's Nuclear Tech - Extended Edition loaded a new chunk \[(-?\d+), (-?\d+)\] in dimension (-?\d+).*?while populating chunk \[(-?\d+), (-?\d+)\]")
def facts(path):
    offsets=Counter()
    sources=set()
    destinations=set()
    lines=[]
    patches=[]
    warnings=0
    text=path.read_text(errors='replace')
    errors={s:text.count(s) for s in ('Unable to parse metadata from hbm:',
        'Mod added a tree entry after memory optimization!', 'Mixin apply failed',
        'InvalidInjectionException','InjectionError','Method overwrite conflict','OptiFine detected, there may be issues')}
    for line in text.splitlines():
        m=patch.search(line)
        if m: patches.append(m[1])
        if 'cascading worldgen' in line.lower(): warnings+=1
        m=cascade.search(line)
        if m:
            x,z,dim,sx,sz=map(int,m.groups())
            sources.add((dim,sx,sz))
            destinations.add((dim,x,z))
            offsets[f'{dim}:{x-sx},{z-sz}']+=1
        if re.search(r'Calling tweak class (?:optifine|org.spongepowered|meldexun)|Detected performance projects|'
                     r'Method overwrite conflict|InvalidInjectionException|Mixin apply failed|'
                     r'OpenGL: llvmpipe|OptiFine\] OptiFine_1|Open GL 3.3 not supported|'
                     r'Texture search took|Preloaded \d+ sprites|Created: \d+x\d+ textures-atlas|'
                     r'OptiFine detected, there may be issues|Baking [0-9]+ models in background|'
                     r'FMLMod:(?:hbm|appliedenergistics2|opencomputers)\{[^}]+\}: [0-9.]+ (?:s|ms)$|'
                     r'Failed to load model hbm:[^ ]+$|Posting dynamic ModelBakeEvent|Skipping .* due to OptiFine delta',line):
            lines.append(line.split(']: ')[-1])
    return dict(counts=errors,patches=patches,cascades=warnings,hbmSourceChunks=len(sources),
                hbmDestinationChunks=len(destinations),hbmOffsets=dict(sorted(offsets.items())),observations=lines)

if __name__=='__main__':
    for directory in sys.argv[1:]:
        for log in sorted(Path(directory).glob('[ABC][0-9]*.log')):
            file=log.with_suffix('.json')
            if not file.is_file(): continue
            data=json.loads(file.read_text())
            details=facts(log)
            assert data['cascadeWarnings']==details['cascades']
            if data['patchLog']: assert data['patchLog']==details['patches']
            data['patchLog']=details.pop('patches')
            data['logDiagnostics']=details
            file.write_text(json.dumps(data,indent=2)+'\n')
