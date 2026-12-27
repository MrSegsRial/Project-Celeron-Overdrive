# Reclamation cloud benchmarks

## What changed

With 1,000 furnaces, 1,000 hoppers and 200 synchronized redstone lamps, SAFE reduced server-thread allocation from 11.283 MB to 5.781 MB per tick relative to Forge, down 48.8%. Awakening used 11.287 MB. In this trial, SAFE also had the lowest mean tick time at all three sizes. **Choose SAFE first.** This workload amplifies lighting work. It says little about a static factory without changing light sources. The counters measure temporary allocations on one thread. They cannot establish a reduction in required heap, process RAM or graphics memory.

This is Linux x86-64 cloud hardware with a two-CPU cgroup quota, Java 8 Corretto 1.8.0_514, ActiveProcessorCount=2 and a 512 MiB initial heap. Neither this quota nor the 1,536 and 2,048 MiB heap limits simulate the N4020 or UHD 600. No server FPS exists. The separate virtual-display checks exercise the controls only.

## Main comparison, 2,048 MiB

[Raw data](results/matrix) · [Computed comparisons](results/comparison.json) · [Reproduction](../lab/README.md)

A is Forge, B is Reclamation with all patches disabled, C is Awakening SAFE, D is Reclamation SAFE, E is BALANCED and F is OVERDRIVE. All use the same separate Forge observer, seed, spawn-relative origin, machine layout and JVM flags. Run order was A C D E F B. Each process warmed up for 60 ticks per size, then recorded two adjacent windows of 80 ticks. Windows share JIT and GC history. One process per case is insufficient for significance or a reliable speedup estimate. The main run used the release candidate before the client renderer fingerprint and BetterFps detection corrections. Neither target was present on these servers.

All six cases agreed at every checkpoint on active lanes, fuel, item transfers, ingot count, per-lane burn and progress digest, entity and tile counts. Final totals were 1,600 iron ingots, 1,000 coal consumed, 44,300 hopper transfers, 200 entities and 3,000 tile entities. Setup, validation, warm-up and shutdown are outside the timing samples. Each row shows mean and nearest-rank millisecond tick times, observed TPS, server allocation in decimal MB per tick, GC count and total milliseconds, end heap in MiB and JVM uptime at server start in seconds.

| Case | Lanes | Mean | p50 | p95 | p99 | TPS | MB/tick | GC count / ms | Heap | Start |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| A | 100 | 10.05 | 0.96 | 83.13 | 126.74 | 20.01 | 1.719 | 0 / 0 | 598 | 37.8 |
| A | 500 | 24.63 | 1.18 | 138.89 | 384.58 | 19.67 | 5.985 | 2 / 167 | 173 | 37.8 |
| A | 1000 | 81.40 | 3.99 | 686.33 | 1755.87 | 12.05 | 11.283 | 3 / 39 | 323 | 37.8 |
| B | 100 | 11.91 | 0.89 | 111.84 | 170.08 | 22.32 | 1.718 | 0 / 0 | 627 | 33.4 |
| B | 500 | 32.91 | 1.09 | 298.32 | 434.26 | 19.89 | 5.988 | 2 / 173 | 213 | 33.4 |
| B | 1000 | 61.50 | 2.37 | 698.81 | 855.50 | 15.87 | 11.283 | 3 / 33 | 357 | 33.4 |
| C | 100 | 11.02 | 1.04 | 91.00 | 150.09 | 32.57 | 1.719 | 0 / 0 | 660 | 40.3 |
| C | 500 | 31.57 | 1.49 | 196.45 | 593.26 | 20.05 | 5.991 | 2 / 294 | 262 | 40.3 |
| C | 1000 | 54.30 | 3.27 | 338.83 | 757.29 | 17.87 | 11.287 | 3 / 29 | 432 | 40.3 |
| D | 100 | 7.08 | 0.91 | 47.57 | 73.12 | 20.00 | 0.875 | 0 / 0 | 522 | 28.4 |
| D | 500 | 22.29 | 1.29 | 185.91 | 300.82 | 20.08 | 3.059 | 0 / 0 | 622 | 28.4 |
| D | 1000 | 38.17 | 2.18 | 246.28 | 537.10 | 19.62 | 5.781 | 2 / 70 | 144 | 28.4 |
| E | 100 | 9.21 | 0.99 | 60.54 | 103.30 | 20.01 | 1.006 | 0 / 0 | 461 | 31.0 |
| E | 500 | 28.81 | 1.22 | 262.76 | 385.56 | 19.86 | 3.540 | 1 / 62 | 662 | 31.0 |
| E | 1000 | 51.70 | 2.60 | 514.45 | 728.17 | 18.64 | 6.691 | 2 / 113 | 386 | 31.0 |
| F | 100 | 8.12 | 1.00 | 81.04 | 90.81 | 20.96 | 1.008 | 0 / 0 | 476 | 26.5 |
| F | 500 | 36.23 | 1.22 | 374.57 | 450.18 | 20.50 | 3.547 | 0 / 0 | 684 | 26.5 |
| F | 1000 | 56.16 | 2.93 | 373.35 | 828.18 | 17.46 | 6.708 | 2 / 26 | 415 | 26.5 |

### Regressions and measurement limits

- At 500 lanes, SAFE p95 rose from 139 to 186 ms against A. E and F averaged 28.81 and 36.23 ms, above A's 24.63 ms. F also trailed C on mean MSPT at 1,000. No tier guarantees monotonically better results.
- E and F allocated about 16% more than D at 1,000 lanes, though both remained below A. Much of the difference occurs on the first pulse tick of each window (roughly 43 vs 34 MB). SPECTRE never ran on the dedicated server. Even E and F, with identical applicable server patches, had different timings. Do not attribute their difference to the rendering patch. A separate run checks the equipment change and lighting state.
- B vs A estimates passive overhead with diagnostics installed, recording off. At 1,000 lanes allocations differed by less than 0.1%. Mean time rose at 100 and 500 and fell at 1,000. This does not isolate profiler CPU cost. Active sampling wall time is recorded separately in WATCHDOG.
- Large bursts from simultaneous lamp changes, catch-up, class compilation and GC make short-window timings noisy. Catch-up may yield more than 20 measured starts per second. End heap fluctuates with GC phase. At 1,000 lanes D had fewer collections than A but more recorded GC time.
- Early short pilots, overlapping exploratory runs and the first idle-world fixture were excluded from this table. Minecraft suspends tile updates in an empty world. The corrected lab keeps its disposable world active and asserts actual progress.

## Mekanism, 1,536 MiB

The [on](results/mek/on.json) and [off](results/mek/off.json) reports use BALANCED and differ in the Mekanism patch veto. These release-candidate runs overlapped other cloud tasks. Use the allocation counters and correctness checks only. The on file is the completed measurement phase retained before a failed first reload assertion, explained in [tests](tests.md).

- Each run checked all 80 block/metadata combinations. Four 200,000-call batches per variant had checksum 2,315,625 each. Without the patch every batch allocated 35,200,000 bytes (176 per lookup). With it the batches allocated 800, 0, 0 and 0 bytes. These numbers include the probe loop. They are specific to this JVM.
- All six checkpoints agreed on vanilla and Mekanism state. Each powered smelter consumed 50 J per tick, spending 11,000 J in the last stage after a test refill. The last snapshot had 1,600 additional iron ingots and 9,000,000 J left across 1,000 smelters. The 1,000-lane mean dropped from 2.579 to 2.401 MB/tick, about 6.9%. No throughput change was requested or assumed. These machine blocks change the lighting workload, so compare only within the pair.
