"""Check local input files against the lab hashes before launching."""
import argparse, hashlib, json, sys
from pathlib import Path
manifest=Path(__file__).resolve().parents[1]/'docs/survival'
def digest(path):
    h=hashlib.sha256()
    with path.open('rb') as f:
        for block in iter(lambda:f.read(1024*1024), b''): h.update(block)
    return h.hexdigest()

def verify(pack,role):
    key='server' if role=='server' else 'client'
    files=json.loads((manifest/'pack.json').read_text())
    if role=='optifine': files.append(json.loads((manifest/'optifine.json').read_text()))
    expected={e['file']:e['sha256'] for e in files if e[key]}
    actual={p.name:digest(p) for p in pack.glob('*.jar')}
    differences=[k for k in sorted(actual.keys()|expected.keys()) if actual.get(k)!=expected.get(k)]
    if differences: raise ValueError('unexpected, missing or changed JARs: '+', '.join(differences))
    print(role,len(expected),'JARs verified')

if __name__=='__main__':
    p=argparse.ArgumentParser()
    p.add_argument('pack',type=Path)
    p.add_argument('role',choices=['server','client','optifine'])
    p.add_argument('--installation',type=Path)
    a=p.parse_args()
    verify(a.pack,a.role)
    if a.installation:
        hashes=json.loads((manifest/'installation.json').read_text())
        for name,h in hashes.items():
            if a.role=='server' and not name.startswith('f59/'): continue
            file=a.installation/name
            if not file.is_file() or digest(file)!=h: sys.exit('Missing or mismatched '+name)
        print('Installation hashes verified')
