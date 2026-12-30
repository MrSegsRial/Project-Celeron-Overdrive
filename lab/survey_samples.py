"""Summarize JDK 8 'jfr print' samples without publishing a full recording."""
from collections import Counter,defaultdict
import json,re,sys

def digest(lines):
    counts=defaultdict(Counter)
    roots=('net.minecraft.client.renderer.', 'net.minecraft.client.particle.', 'appeng.', 'com.hbm.',
           'meldexun.', 'org.embeddedt.', 'net.optifine.', 'dev.mrsegsrial.overdrive.')
    event=None
    for line in lines:
        if line.startswith('jdk.'):
            event=line.split()[0]
            thread=None
            frames=[]
            continue
        if not event: continue
        match=re.match(r'  (?:eventThread|sampledThread) = "([^"]+)"',line)
        if match: thread=match[1]
        match=re.match(r'    ([\w.$]+)\(',line)
        if match: frames.append(match[1])
        if line.startswith('}'):
            if thread in ('Server thread','Client thread','main'):
                owner=next((f for f in frames if f.startswith(roots)),None)
                counts[thread+' / '+event][owner or '(unattributed)']+=1
            event=None
    if not counts: raise ValueError('no samples on game threads')
    return {k:dict(total=sum(v.values()),top=dict(v.most_common(12)),
                   byPrefix={p:sum(n for method,n in v.items() if method.startswith(p)) for p in roots})
            for k,v in sorted(counts.items())}
if __name__=='__main__':
    print(json.dumps(digest(sys.stdin),indent=2))
