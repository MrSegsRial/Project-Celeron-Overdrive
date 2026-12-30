"""Median of per-launch measurements, including tails. Never pool unequal trials."""
from collections import defaultdict
from pathlib import Path
from statistics import median
import json, sys
from survival_report import summarize

def compare(folder):
    rows=summarize(folder)
    cases=defaultdict(dict)
    for name,r in rows.items():
        cases[name[0]][name[1:]]=r
    if set(cases)!=set('ABC') or len({tuple(sorted(c)) for c in cases.values()})!=1:
        raise ValueError('match A/B/C trials before comparison')
    print('## '+('OptiFine' if folder.name=='optifine' else folder.name.title())+'\n')
    print(f"{len(cases['A'])} launches per case. Each column gives the median of per-launch results. "
          'Differences use unrounded medians. Positive means a larger value.\n')
    print('| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |')
    print('|---|---:|---:|---:|---:|---:|')
    def row(label,key,scale=1):
        def lookup(r):
            for k in key.split('.'):
                if r is None: break
                r=r[k]
            return None if r is None else r/scale
        def value(group):
            a=[lookup(r) for r in group.values()]
            return None if None in a else median(a)
        a,b,c=[value(cases[i]) for i in 'ABC']
        def diff(x):
            if not x or c is None: return '—'
            return f'{100*(c/x-1):+.1f}%'
        print('| '+' | '.join([label]+['—' if v is None else f'{v:.2f}' for v in (a,b,c)]+[diff(a),diff(b)])+' |')
    row('Startup s','startupMs',1000)
    row('Observed peak RSS MiB','peakRssBytes',2**20)
    row('Peak sampled heap MiB','peakHeapBytes',2**20)
    row('Peak sampled committed MiB','peakCommittedBytes',2**20)
    row('Peak before GC MiB','gc.peakBeforeGcBytes',2**20)
    row('Last after GC MiB','gc.lastAfterGcBytes',2**20)
    row('Last after full GC MiB','gc.lastAfterFullGcBytes',2**20)
    row('GC events','gc.count')
    row('GC events/s','gc.eventsPerSecond')
    for k in ['p50','p95','p99','maximum']:
        row('GC '+k+' ms','gc.pauseMs.'+k)
    row('GC total ms','gc.totalMs')
    row('Cascading warnings','cascadeWarnings')
    if 'fps' in next(iter(rows.values())):
        row('World ready s','worldReadyMs',1000)
        row('FPS','fps')
        for k in ['p50','p95','p99','maximum']:
            row('Frame '+k+' ms','frameMs.'+k)
        row('Frames over 50 ms','framesOver50ms')
        row('Client thread MiB/s','clientBytesPerSecond',2**20)
    else:
        row('Startup chunk loads','chunks')
        row('Chunk loads/s','startupChunkLoadsPerSecond')
        for n in ['100','500','1000']:
            key='stages.'+n+'.'
            for k in ['mean','p95','p99']:
                row(n+' lanes '+k+' MSPT',key+'mspt.'+k)
            row(n+' lanes TPS',key+'tps')
            row(n+' lanes KiB/tick',key+'bytesPerTick',1024)
            row(n+' lanes MiB/s',key+'bytesPerSecond',2**20)
    return rows

if __name__=='__main__':
    root=Path(sys.argv[1])
    print('# SURVIVAL measurements\n')
    print('See [method and limitations](../survival.md) before interpreting these results. A dash indicates unavailable data.\n')
    for name in ('server','client','optifine'):
        if name!="server": print()
        rows=compare(root/name)
        (root/name/'summary.json').write_text(json.dumps(rows,indent=2)+'\n')
