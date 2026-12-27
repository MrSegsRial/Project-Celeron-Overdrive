# Phantom · The Rising Festival

## Choosing a profile

Start with SAFE. At 1,000 lanes the short trial measured 7.003 MB of server-thread allocation per tick with Phantom SAFE and 7.002 MB with Reclamation SAFE. The new work primarily affects client rendering. The tests do not establish a server speedup over Reclamation or a hardware FPS gain.

## Client observations

[Raw WATCHDOG exports](phantom/client) · [Reproduction](../lab/README.md)

The virtual display used software rendering, 854×480, render distance 3, fast graphics, a 30 FPS cap, 1,536 MiB Java heap and BetterFps 1.4.8. Disposable copies of the same Superflat save opened at the same position. The test fixture injected 96 ambient water particles per active client tick. It stressed queue handling in air. This workload is deliberately artificial.

- With the limit at 16, a 12-second F9 recording measured 16 active particles on average across 24 snapshots and 19,280 rejected specks. Manual stop also exported correctly.
- Without the limit the 12-second recording averaged 110.83 active particles across 23 snapshots, including other effects. A slime attacked the player and the player died after this interval. A second recording in that session was excluded.
- With AE2 installed and the budget enabled, all ten eligible patches applied. The recording counted 19,200 reductions. The startup log and F8 display confirmed the renderer changes. This is a loading and visibility smoke test. There was no image-difference or physical GPU test.

Mob behavior and concurrent workloads differed. The raw frame intervals, client CPU durations and FPS are diagnostic checks only. They do not isolate a gain from the budget. The lab cannot model an Intel UHD 600, thermals or shared system RAM. GPU timings, precise tile renderer calls and rebuild counters are unavailable. No entity, projectile or tile visibility settings changed.

## AE2 isolated render loop

[Allocation batches](phantom/cable.json)

The original and transformed rv6-stable-7 CableBusTESR methods ran against instrumented callbacks. All 4,096 part-presence and dynamic-flag combinations per variant matched expected lookup order, draw order and coordinates, partial ticks and destruction stage. Null and unrelated tiles returned normally. Four alternating measured batches of 200,000 calls each allocated 8,000,000 bytes in the original loop and zero in the patched loop with tier-one compilation. This isolates a six-element clone. It omits actual part and GPU work. No allocation rate for an entire AE2 network follows from this test.

## Server measurements

[Raw windows](phantom/matrix) · [Computed statistics](phantom/comparison.json)

Java 8 Corretto 1.8.0_514, Forge 14.23.5.2860, Linux cloud, two-CPU quota, 512 MiB initial and 1,536 MiB maximum heap, tier-one compilation. Each independent JVM ran 100, 500 and 1,000 lanes in order, with 10 warm-up ticks and two 30-tick windows per size. The first longer series was interrupted by a workspace restart and excluded. The short series ran in order A E F I J D K L B C G H. Some processes overlapped client tests, builds and the factory run. CPU scheduling delays are a major confounder. This is a correctness and allocation comparison. Do not rank CPU efficiency by these timings.

E used the water-budget milestone, F and the veto cases ran during development of the optional reporting and client adapter. These changes do not target this dedicated workload. The final build ran the mixed test and later server cases. All server frame fields are null. See the lab guide for exact switches.

### Why BALANCED differed

The roughly 16% excess in Reclamation's long default-JIT series did not reproduce with tier-one compilation. The earlier 1,536 MiB follow-up also showed 7.260 versus 7.251 MB/tick at 1,000 lanes. In Phantom's short test the following observations help separate causes.

- Disabling only raw light raised SAFE from 7.003 to 11.038 MB/tick. Disabling light removal alone raised it to 7.520. The two lighting effects interact. Avoid adding their deltas.
- At steady non-pulse ticks, E and I (equipment disabled) used 463,224 bytes versus 455,224 in F and J (equipment enabled). The 8,000-byte difference is consistent with 200 avoided 40-byte slot arrays. The facing vector veto did not affect these samples. The original discrepancy was concentrated on synchronized lighting ticks.
- Stack sampling and rendering diagnostics were off. E, F, I and J each recorded one GC at the largest stage. No accumulating cache was introduced. JVM optimization and workload variability remain plausible, with insufficient evidence to identify a unique cause. No repeatable server regression was isolated to the equipment patch.
- B with all patches disabled averaged 11.680 MB/tick against 11.441 for A. This passive difference includes unrelated run variation. For example the first tick of both windows and ordinary non-pulse allocations matched. Benchmarking overhead was not independently isolated. SAFE mean tick time was worse than A in this short trial. The timing and allocation columns answer different questions.

### All twelve server cases

Across six checkpoints the machine, lighting, tile and entity comparisons matched. Final counts were 100 iron ingots and 14,400 transfers. The first 100 lanes ran for 210 ticks. The remaining furnaces were active but had yet to reach their first ingot. The columns below show decimal MB allocated per tick on the server thread, then the largest stage's tick durations in milliseconds. Full GC, TPS, heap, duration and startup measurements are in the linked JSON.

| Case | 100 | 500 | 1,000 | Mean ms | p50 | p95 | p99 |
|---|---:|---:|---:|---:|---:|---:|---:|
| A · Forge | 1.733 | 6.058 | 11.441 | 103.24 | 3.34 | 582.18 | 1471.19 |
| B · Disabled | 1.733 | 6.058 | 11.680 | 164.87 | 4.14 | 1409.43 | 2545.05 |
| C · Awakening | 1.733 | 6.058 | 11.557 | 151.50 | 4.45 | 979.22 | 2377.76 |
| D · Reclamation SAFE | 1.023 | 3.780 | 7.002 | 138.42 | 4.55 | 728.09 | 2293.12 |
| E · Phantom SAFE | 1.023 | 3.780 | 7.003 | 178.13 | 6.37 | 1203.14 | 2810.28 |
| F · BALANCED | 1.022 | 3.779 | 6.993 | 155.25 | 6.22 | 1016.11 | 2150.41 |
| G · OVERDRIVE | 1.022 | 3.724 | 7.033 | 133.50 | 5.25 | 887.73 | 2062.87 |
| H · Water opt-in | 1.022 | 3.736 | 6.980 | 165.59 | 6.62 | 863.90 | 2889.67 |
| I · F minus equipment | 1.023 | 3.724 | 7.008 | 131.24 | 6.07 | 953.44 | 1852.19 |
| J · F minus vector | 1.022 | 3.720 | 7.002 | 98.71 | 4.25 | 538.07 | 1462.55 |
| K · E minus raw light | 1.653 | 5.781 | 11.038 | 192.29 | 6.03 | 1096.69 | 2687.71 |
| L · E minus removal | 1.103 | 4.049 | 7.520 | 159.78 | 5.91 | 1372.35 | 2788.43 |

### Full-length technology check

The [mixed run](phantom/factory.json) used 2,048 MiB and BALANCED with 60 warm-up ticks plus two 80-tick windows per size. At 1,000 lanes there were 4,004 loaded tiles. Vanilla furnaces and powered Mekanism smelters each produced 1,600 ingots. Hoppers moved 44,300 items. The single GTCEu LV furnace produced four items and exhausted its test charge. The AE2 cell held 12 cobblestone and the chest was powered. All six checkpoints matched the recovered Reclamation mixed report for production, transfers, lighting digest, GT output and energy, AE cell and Mekanism state.

At the last timed checkpoint the smelters held 9,000,000 J. Forge finished another 40 ticks before stopping. Before save and after reopening all 1,000 smelters matched at 7,000,000 J total with 1,600 ingots. The additional two million joules are accounted for by 40 ticks × 50 J × 1,000 machines. Reload assertions cover the smelters only. These fixtures do not verify complete world integrity, fluid routing, logistics, multiblocks, autocrafting or production packs.

### Reversed-order repeat

With the final JAR and no concurrent game processes, the [F then E repeat](phantom/repeat) matched across all six checkpoints. At 1,000 lanes SAFE used 7.010 MB/tick and BALANCED 6.994 MB/tick. Mean tick times were 94.13 and 93.88 ms respectively. Corresponding p95 values were 519.89 and 523.45 ms. The intense synchronized lamp bursts still overwhelmed this setup. This provides a second check against a consistent BALANCED allocation penalty under these JVM settings. Neither run identifies the original JIT-level cause.
