# SURVIVAL test record

See [Forge 2859 results, checks and remaining hardware tests](survival.md). Earlier results below apply to their original builds.

# Awakening test record

Test environment — Linux x86-64 cloud machine, two-CPU quota, Amazon Corretto 1.8.0_514, Gradle 8.10.2, Minecraft 1.12.2, Forge 14.23.5.2860. Separate client and server JVMs each used `-Xmx1536m`. No additional content mods. Worlds were disposable Superflat saves.

## Automated checks

`./gradlew clean build` passed with 10 tests, zero failures and zero skips.

- Loaded the real SRG-remapped vanilla class and the transformed class in separate class loaders. Compared 10,000 random choices and the next RNG state, 729 combinations including NaN, infinities, signed zero and ties, and 10,000 seeded random vectors. Public values arrays remained defensive copies.
- Checked profile selection, individual opt-out, unknown profile fallback, duplicate IDs, altered instructions in just one method, missing targets and malformed input.
- Checked bounded window rollover, all-run versus rolling averages, nearest-rank percentiles, rate reset, unavailable GC counter deltas, duration bounds, opt-in settings, exact version adapter gating and sampled frame selection.

## Runtime smoke tests

The final JAR was run on both sides and the saved worlds reopened. Both startup markers cleared. A separate initial launch that stopped at the EULA prompt left a marker and exercised the warning on restart.

| Check | Observed result |
| --- | --- |
| Dedicated server on loopback, SAFE | Reached ready state. Random patch applied, vector disabled. A placed chest and armor stand survived reload. |
| Console start, status and timed export | 8-second run recorded 160 ticks, 1 entity, 1 tile and 625 loaded chunks at the end. Both client frame fields were null. |
| Console manual stop and server shutdown during recording | Two readable files with respective reasons `manual stop` and `world closed`. |
| Integrated server, BALANCED | Both patches applied. F8 toggled the HUD. F9 started a timed run and manually stopped another. Save and quit completed. |
| Sampling and export | A 10-second run with a 6-second sampling limit recorded 212 frame intervals, 200 ticks and stack hits including an entity update. The HUD displayed estimates and the saved filename. |

All five final JSON files parsed. Version metadata, active mod IDs, adapter states, patch totals, GC deltas, tick observations and percentile ordering were checked. Client and dedicated runs were different workloads. These counts confirm instrumentation only.

The client ran at 854×480 under a virtual X display with software rendering, a 30 FPS cap and render distance 3. The test instance lacked optional sound assets, narrator natives and online profile access. An earlier dedicated run logged a Forge JLine console appender exception during batched console input. The final run used plain console output with JLine disabled. No additional content or performance mods were tested.

## Still unverified

No N4020 / UHD 600 hardware run, large industrial pack, long soak, graphics-driver comparison, authenticated multiplayer client connection or multi-coremod launch matrix has been tested. No performance gain or third-party machine equivalence is claimed. Compare controlled runs using the README procedure.

## Reclamation recovery

The original workspace survived. All 16 tests passed on the Java 8 build. The original six-way allocation comparison was regenerated from raw reports. The extra 1536 MiB lamp and armor stand runs matched across Forge, SAFE and BALANCED. The dedicated console produced timed and manual exports with the raw light veto and a previous properties file. The client opened an Awakening save. F8, timed F9 and closure export worked. The client reports here predate the final BetterFPS marker and renderer fingerprint corrections. The corrected launch recognized BetterFPS 1.4.8 and applied quad bounds.

A first reload compared the last sample to a later save. Forge finished queued ticks after shutdown was requested. The corrected observer measures at server stopping. The 1,000 smelters matched on reload at age 291 with 1,600 ingots and 5,450,000 J remaining. An initial mixed test used the wrong GT tier index and a subsequent run hit the 60-second watchdog under concurrent load. Both failures are excluded from performance comparisons.

## Known limitations

No physical N4020 test, full pack, authenticated multiplayer, prolonged soak, network topology, fluid, multiblock or autocrafting validation. Sampling is optional and can significantly affect results. See the benchmark report for regressions.

The isolated mixed retry passed with Mekanism 9.8.3.390, GTCEu 2.8.10-beta, CodeChickenLib 3.2.3.358 and AE2 rv6-stable-7. The smelters produced 1,600 ingots. The LV furnace produced four items before exhausting its 2,048 EU. The powered ME chest accepted 12 cobblestone. Forge reported duplicate copper and tin recipes between mods. These recipes were outside this workload.

## Phantom release candidate

The offline clean Java 8 Gradle build and labJar completed. All 21 JUnit tests passed with zero failures, errors or skips. New checks include explicit budget gating, strict Forge queue matching and repeat rejection, admission resets, unaffected effects, hysteresis, frame sample limits and unavailable metrics. The isolated AE2 check repeated the callback and allocation results. Rebuilding produced a byte-identical mod JAR with SHA-256 dac7d00804f45b5176e1628f05564e40835726468075885fe5cae7f22dfea9d9.

See [Phantom measurements](phantom.md) and [runtime matrix](compatibility.md#runtime-matrix). The time-limited, disposable singleplayer tests covered F8 visibility, F9 timed and manual exports, saving, renderer loading and particle queue limits. BetterFPS ran in all three clients. The AE2 launch used the final binary. The virtual display lacks narrator natives and authenticated profile access. The stand-alone adapter test uses Log4j's fallback logger. No compatibility with other renderer replacements is inferred.
