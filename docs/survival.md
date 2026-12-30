# SURVIVAL 0.0.4 candidate · test record

[Measurements](survival/measurements.md) · [Raw files](survival/) · [Reproduction](../lab/SURVIVAL.md) · [Patch inventory](compatibility.md)

Use disposable worlds only. **Test the server first.** The synthetic server workload used fewer temporary bytes per tick, but the standard client had worse frame tails. This candidate is awaiting N4020 and N5030 tests.

## What changed

The project now builds against Forge 14.23.5.2859. SAFE reuses three verified array optimizations with the exact build guard retargeted. Earlier versions require 2860. PHANTOM loads on 2859 and declines the three patches, so this comparison measures the benefit of making those paths eligible on this specific Forge build. It does not establish that 0.0.4 beats PHANTOM on 2860.

HEAPWATCH adds recording-only heap pressure data at roughly one-second intervals and collector snapshots when supported. Enable it with `heapWatch=true` and restart. Allocation rates already use thread counters at recording boundaries. Timing comparisons keep all these recordings off. The registry now checks for specific OptiFine changes and reports more projects. No new tick, rendering, machine, terrain or recipe shortcut is enabled.

## Method

- A is the pack alone, B adds PHANTOM v0.0.3-rc.1, C adds SURVIVAL. The same independent observer is included in each group. All use fresh configurations, SAFE where applicable and seed 731081. Existing saves, resource packs and personal settings were unavailable. All worlds were disposable.
- Linux x86-64 cloud environment, Corretto 8u514, two pinned logical CPUs with a two-CPU quota and 8 GiB available to the environment. The host did not permit a 4 GiB cgroup. Each JVM used 512 MiB initial and 2048 MiB maximum heap, Parallel GC and tiered compilation capped at level 1. This affects allocation elimination and throughput. The experiment does not reproduce Windows 10, Java 8u513, the physical SSD, an N4020, a four-core N5030 or integrated GPU memory sharing.
- Dedicated server, view 8. Each lane uses a vanilla furnace, hopper and chest. Every fifth lane also has a lamp circuit and armor stand. Synchronized light updates every ten ticks deliberately stress propagation. Sizes grow from 100 to 500 to 1,000. Each size gets 20 warm-up ticks and two 25-tick windows. TPS uses complete start intervals within each window, MSPT uses Forge START to END, and server-thread allocation comes from per-tick MXBean deltas. Bytes/s is mean bytes/tick times the observed tick rate. Setup is outside the windows. The entire modpack is loaded but this is a synthetic workload.
- Client, distance 6, default window, fast graphics, mipmaps and vsync off, 30 FPS cap. An offline integrated world on Xvfb with Mesa llvmpipe runs 120 warm-up client ticks then records 360 consecutive render-event intervals. The player looks at the same location at noon. FPS is interval count divided by elapsed time. Client-thread bytes/s includes all client work during the window. The software renderer shares CPU with simulation. Null audio and the limited asset installation also differ from a normal game.
- Startup is JVM uptime at server started or the first main-menu tick. Client world-ready is the first in-world tick with no GUI. Before-GC heap and post-GC snapshots come from Java 8 logs for the whole process, including startup and shutdown. The last full collection may be early. Survivor bytes are a live-set proxy. GC frequency uses intervals between first and last events. GC tails use nearest rank. Isolated slow collections can dominate short trials.
- Process peak is the largest Linux VmHWM observed at half-second polls. Used and committed heap peaks sample the fixture window at frame or tick boundaries. Heap, native memory, RSS and driver allocations are different quantities. Chunk throughput counts server-side load events from first to last during fresh-world startup. Generation and loading are combined, with possible additional dimensions. There is no isolated chunks-generated-per-second measurement.
- The report checks exact loaded versions, SHA-256 of mod files and fixture, common JVM options, workload lengths, camera or server origin, entity and tile counts, lane activity, inventories, fuel, transfers and light digests. Fresh HBM generation can vary even at a fixed seed. Neither startup work nor scheduling can be guaranteed identical. Comparisons are descriptive and cannot establish statistical significance.

## Pack and compatibility

The [manifest](survival/pack.json) pins filenames, sizes and SHA-256. The 16 server JARs matched the shared folder hashes. The 21-JAR client follows the screenshot. Its five additional files were obtained from project distribution services at the listed versions. The separate [OptiFine file](survival/optifine.json) came from the user. No JAR was changed on Drive. No third-party mods are shipped. Mekanism, Ender IO, EnderCore and Galacticraft are excluded from every pack run.

| Group | Observed behavior and limits |
|---|---|
| HBM NTM Extended 3.0.3 | Cascading loads occur without Overdrive. Three inventory models report errors, including gun_egon, gun_jshotgun and boltgun. GL 3.3 effects were disabled by the pack. |
| AE2 rv6-stable-7, OpenComputers 1.8.10, backpack 3.0.2 | Registered. Signature warnings for AE2 and backpack occur in controls. Verify provenance before installation. |
| Apotheosis 1.12.5, Placebo 1.6.1 | Supplied builds report 1.12.4 and 1.6.0 to Forge respectively. Files are pinned by hash. |
| JEI 4.24.0.1043, Corpse, AppleSkin, Hwyla | Present on both sides. JEI logs late additions to its optimized search tree. Search correctness needs manual review. |
| Jade 0.1.0, Mouse Tweaks 2.10.1, Entity Culling 1.6.3 | Client only. Entity Culling reports an unresolved version placeholder to Forge. GUI interactions and occlusion accuracy remain unverified. |
| ConfigAnytime 3.0, MixinBooter 12.8, MixinBootstrap 1.1.0, spark 1.6.3 | Pack loads with these present. MixinBooter supplies the Mixin service. No separate spark recording in timed runs. |
| VintageFix 0.7.2, Universal Tweaks 1.21.0 | Existing optimizations active. VintageFix has chunk-provider final-field warnings. No rewrites of their code. |
| Nothirium 0.4.9-beta and RenderLib 1.4.5 | Nothirium's debug overlay search overwrite wins, RenderLib skips its overwrite. Present in the control. |
| OptiFine G6 pre1 | Separate client track only. OptiFine tweaker precedes MixinTweaker, Nothirium and RenderLib in the observed call sequence. An OptiFine compatibility warning logs at FATAL level in the control but the client continues. HBM texture metadata errors require manual review. |

The Overdrive core plugin requests sorting index 1101. Class fingerprints or instruction checks validate the bytes received. Tweak invocation order does not prove final transformation order. Matching OptiFine deltas veto the corresponding SPECTRE targets even if a later rewrite would be invisible at verification time.

## Server findings

Across nine separate launches the 1,000-lane stage used a median 10,446 KiB/tick for the control, 10,611 for PHANTOM and 6,541 for SURVIVAL. This is a reduction of 37.4% against the control and 38.4% against PHANTOM. Measured server-thread throughput fell from 57.85 to 40.37 MiB/s despite more ticks completed per second. The 100- and 500-lane reductions per tick against the control were 26.8% and 30.4%.

The 1,000-lane median of mean tick times was 167.78, 170.31 and 156.73 ms respectively. Median TPS rose from 5.70 to 6.18 against the control. This fixture still misses a 50 ms tick budget by a wide margin. The p95 tick time improved against A but was 4.1% worse than B. The median of per-run GC p95 values was 20.6% below A, heavily influenced by startup. Process RSS was 4.24 MiB higher than A. There is no 100 MB process-memory win. Synchronized lamp updates make this a favorable workload for the two light propagation changes. The experiment cannot attribute the full effect to either method individually.

All recorded windows had active lanes and matching fuel, transfer, output, state and light checks. The final snapshot had 100 ingots, 14,400 transfers, 1,000 coal, inventory and progress hash `93bd3f18351c9e55` and light hash `5f52a2fead168581`. These checks cover the observed slices. They cannot prove save safety in every world or correct operation of every mod.

### WORLDKEEPER

In all nine server launches Forge attributed 23 or 25 cascading loads to HBM in dimension 0, from 15 or 16 distinct source chunks. The most distant recorded offsets reached two chunks along an axis. The raw JSON records offsets as dimension followed by destination minus source coordinates. The control reproduces this behavior. Warning count is not a timer, and variation at a fixed seed limits throughput comparisons. The measured load rate includes fresh generation and other startup work. No generation order, random source, structure placement or log behavior changed. Any fix requires tracing an individual generator on a disposable copy and comparing generated structures before and after.

### OptiFine G6 pre1

In the matched series the median FPS values were 23.83, 24.60 and 25.45 for A, B and C. Median frame p95 was 60.37, 56.09 and 51.77 ms. SURVIVAL took 5.4% longer to reach the menu than A and client allocation per second was 1.5% higher. The apparent frame improvement is sensitive to the mismatched trial described below. Substituting the excluded attempt for the matched retry gives 22.54 FPS and a 61.99 ms p95 for C, reversing both comparisons against A. No reliable OptiFine speedup is established.

Every matched OptiFine run logged 409 HBM texture metadata errors. Every standard client run logged zero of that message. All 18 matched clients recorded the same debug-overlay overwrite conflict. No tested run reported InvalidInjectionException, InjectionError or Mixin apply failed in captured stdout. These are observations of these specific configurations. They do not certify visual correctness. No OptiFine binary is included in this project.

## Optional diagnostics and compatibility checks

Two [standalone dedicated-server exports](survival/diagnostics/) on Forge 2859 and a 1,536 MiB heap recorded six samples on timed completion and three on manual stop. Both reported unavailable post-GC bytes with no in-window collection. The server ran without content mods, accepted commands and shut down normally.

A separate [OptiFine survey](survival/diagnostics/survey1-watchdog.json) enabled OVERDRIVE, the particle toggle and additional diagnostics. Both fill operations succeeded. Adding 32 empty AE2 drives and 32 idle HBM electric furnaces raised the final client tile count from 166 to 230. All six eligible non-SPECTRE changes applied, including the AE2 cable renderer. All four SPECTRE targets declined due to the two G6 pre1 class deltas. No patch failed. The test does not show cable rendering costs or confirm processing rates in a powered network.

HEAPWATCH collected ten readings in ten seconds. Its one 84 ms notification agrees with 84.30 ms in the corresponding GC log. The reported post-GC heap was 570,203,008 bytes. No major collection occurred in the window. The 76 sampling attempts included five HBM furnace tickable frame hits. These are sampled stacks, not direct timings. Stack capture alone accumulated 822 ms of wall time including scheduling delays. Leave sampling off for performance comparisons. No active particles were counted in the 19 observations.

## Client findings

With the standard pack the median launch averaged 25.24 FPS without Overdrive, 23.23 with PHANTOM and 23.97 with SURVIVAL. Median p95 frame time was 55.62, 59.84 and 59.67 ms. SURVIVAL was 5.0% slower by FPS and had 7.3% worse p95 versus A, with 60 intervals over 50 ms versus 38. The median p99 rose from 79.37 to 123.86 ms. C3 had 164 intervals over 50 ms. A 360-interval p99 depends on the fourth slowest interval. The short samples and shared software renderer limit attribution. Keep the regression visible until longer physical runs resolve it.

Client process peak RSS fell by 34.47 MiB relative to A, short of the 100 MB target. GC p95 fell 18.2% including startup. Less time in the tail of full-process GC measurements did not translate into better in-world frame tails. A dedicated server can run this mod without requiring a client installation.

## Changes declined or deferred

| Investigation | Decision and evidence |
|---|---|
| SPECTRE II | No new render traversal rewrite. Inspection found repeated EnumFacing array reads in RenderGlobal.func_174970_a. The installed renderer stack already transforms RenderGlobal. Neither call frequency nor final ownership warrants a second traversal implementation. |
| CHUNKFLOW | No client queue budget. Teleport and startup produced bursts, but the fixture does not identify mesh rebuild time separately from GC and integrated world loading. Deferring arbitrary work risks missing sections or stale lighting. |
| ATLAS | No texture downscaling, atlas replacement or model eviction. The first standard control collected 18,162 sprites, created an 8192×8192 atlas and reported 8,662 background bakes. A single full RGBA8 level at those dimensions is 256 MiB by arithmetic, not a measured resident-memory saving. VintageFix is already managing resources. Additional eviction needs reload and visual equivalence tests. |
| FORGEHEART II | VintageFix's first standard control attributed 1.313 s to AE2, 947.6 ms to HBM and 226.5 ms to OpenComputers during dynamic model bake events. Those are startup costs. The separate idle scene cannot justify a machine tick change. Ender IO was excluded by request. |
| Particle control | Kept the existing exact-class ambient water-mote cap off by default. No general particle throttle. The survey had no active particles and OptiFine touched the queue target. Combat and machine effects were left alone. |
| WORLDKEEPER | Record cross-chunk loads. Do not suppress warnings, alter random draws or move generation off the main thread. |

## Physical acceptance checklist

1. Verify the JAR hash, back up the pack and create throwaway copies of a representative world. Use a clean non-OptiFine baseline first. Keep the existing renderer configuration fixed within each comparison.
2. On the N5030 use view distance 8. Run the same powered factory and compare a control with server-only SAFE. Check energy, outputs, inventories, transport, chunk borders and reload behavior before judging MSPT. A heavily loaded server may still miss 20 TPS.
3. On the N4020 use Java 8u513 x64, distance 6 and at most 2048 MiB heap. Compare no client mod, diagnostics only and SAFE. Repeat with G6 pre1 as a separate series. Inspect the HBM models, particle feedback, debug overlay and chunk seams. Track Windows working set, swap pressure and driver behavior. Linux RSS fields are unavailable on Windows.
4. Alternate order. After five minutes of warm-up collect three recordings of the same route for at least 60 seconds each. Compare frame tails, visible hitches and memory pressure. Leave sampling and HEAPWATCH off during timing trials. Use the same external measurement method when the mod is absent.
5. Remote multiplayer, shader packs, active AE2 networks, late-game HBM production, long-lived saves, real Windows audio/assets and hardware stability remain unverified. Do not promote a stable release until both machines have been tested.

## Profiling detail

In [the independent JFR survey](survival/diagnostics/samples.json) Java 8 named client thread 1 `main` in the recording. Across startup and play, 2,615 execution samples on this thread included 110 innermost matching frames in the texture stitcher's slot routine, 95 in HBM's Wavefront OBJ loader and 92 in the texture sprite routine. Of 101 new-TLAB samples on this thread, 15 matched the vanilla renderer namespace, 17 HBM and 7 AE2. The integrated server had 578 execution samples, with 45 matching HBM DungeonToolbox.generateOre and 16 AE2 CompassService.updateArea. Ore generation costs are a lead for investigation. The samples do not identify the generator responsible for the cascade warnings. No new patch follows from these counts alone.

The label is the innermost matching package among the configured prefixes at a maximum of 32 frames. It is not necessarily the executing method. Execution samples, allocation-buffer refills, stack captures and direct counters have different denominators. The raw JFR is private because it can include environment and process data. The JSON, GC log, stack summaries and extraction command are supplied.

## Verification

The [24 Java tests](survival/junit.json) passed on a clean offline Gradle build. The rebuilt JAR matched the tested artifact byte for byte. SHA-256 is `e0a4928fb1c79a49742370c0a317f68119b92f56ab3398d6d9e18aa1ac949791`. The laboratory classes are compiled separately. All pack inputs and the client observer were checked against the recorded hashes.

The [first OptiFine C3 attempt](survival/excluded/C3.json) completed with 145 client tiles instead of 166. The comparison rejected it before calculating medians. It averaged 22.4 FPS. Its JSON and GC log are retained under `excluded/`. The retry used the original observer bytes and identical settings after the planned series. A different final loaded count is not evidence of tile loss. The observer counts only loaded client-side tiles. The reason for the discrepancy remains unknown.
