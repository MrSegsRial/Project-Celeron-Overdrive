# Celeron Overdrive · 0.0.4 SURVIVAL

**Testing candidate for Minecraft 1.12.2, Forge 14.23.5.2859 and Java 8 x64.** Use SAFE for the first launch. Validation on the N4020 and N5030 is pending. There is no stable 0.0.4 release.

This standalone client and server mod reduces temporary arrays in verified direction and lighting queries. WATCHDOG records frame intervals, server ticks and JVM activity. The optional HEAPWATCH extension adds sampled heap peaks and post-collection measurements. No gameplay updates are skipped.

Start with server-only testing. The standard client had worse frame tails in the software-rendered lab. See the [pack comparison and compatibility notes](docs/survival.md) and [raw measurements](docs/survival/measurements.md). Forge 2860 experiments remain under [PHANTOM](docs/phantom.md) and [RECLAMATION](docs/benchmarks.md). The SURVIVAL patch guards require 2859.

## Install

1. Back up your saves and use a disposable world for testing. Install the exact Forge build above.
2. Place `celeronoverdrive-0.0.4.jar` in the instance's `mods/` directory. Remove older copies. No content mods are required.
3. Launch once to generate [config/celeronoverdrive.properties](src/main/resources/celeronoverdrive.properties). Restart after editing any property. The client and dedicated server each use their own file.

Either side can run independently. The mod has no network channel. A remote client sees local frames, JVM statistics and client entity counts. Run the command on the server to obtain server data. Singleplayer combines both sides in one report.

## Controls

| Action | Effect |
| --- | --- |
| F8 | Toggle the WATCHDOG overlay in a world |
| F9 | Start or stop a local recording and show the overlay |
| `/overdrive start [seconds]` | Start a server recording, 1–3600 seconds, default 60 |
| `/overdrive status` | Check the countdown or latest export status |
| `/overdrive stop` | Finish early and save |

Rebind both keys in Options → Controls → Celeron Overdrive. Commands require permission level 2. Omit the slash in the dedicated console. F9 works in singleplayer without cheats. The integrated server and local client share one recording. Closing a world ends the recording. Files are written under `celeronoverdrive/watchdog-<startEpochMillis>.json` in the instance root. Check the log for a completed export before exiting.

## Settings and safety

Profiles are cumulative. See the [patch inventory and compatibility matrix](docs/compatibility.md) for exact targets and limits.

| Profile | Additional eligible work |
| --- | --- |
| SAFE (default) | Random facing and two light propagation loops |
| BALANCED | Vector facing, living entity equipment checks, two client model face loops, supported Mekanism machine metadata and AE2 cable face lookups |
| OVERDRIVE | Client quad bounds calculation and eligibility for the opt-in water effect limit |
| WAAAAAGH | Reserved for explicitly experimental changes. None ship in this build |

Use `patch.<id>=false` to veto any one patch, for example `patch.void.raw_light=false`. Use `patches=false` for diagnostics only or `adapters=false` to prevent optional adapter registration. Existing files are preserved. Missing keys take the [packaged defaults](src/main/resources/celeronoverdrive.properties), including the newly eligible patches. Restart after every file change.

Set `benchmarkSeconds` for F9 and the command default. During a recording, `sampleStacks=true` samples the local server for up to `sampleSeconds` (1–120, default 15). Alternatively `extendedProfiling=true` enables sampling with entity and tickable update class breakdowns and package-owner estimates. Both switches default off. Stack capture can be costly. Leave both off for timing comparisons. The HUD uses `--` and JSON uses `null` for unavailable values. See [measurement boundaries](docs/architecture.md).

Set `heapWatch=true` before launch for roughly one heap reading per second during a recording, plus extra GC details. Check the exported `heapWatch` section. Thread allocation rates are included independently when available. No setting triggers a collection.

### Optional client settings

- For detailed F9 reports set `renderDiagnostics=true`. CPU time covers the entire client thread. Active particles and Minecraft's entity counter are sampled twice a second. Unsupported metrics such as GPU time are null.
- To reduce ambient underwater specks, choose OVERDRIVE and set `patch.spectre.water_motes=true`. Set `waterMotesPerTick` from 1 to 256 (default 16). This is the maximum number of new specks per client tick. Under sustained low frame rates the limit gradually falls. F8 shows the limit and reductions since world entry. Both rendering diagnostics and visual reductions default off.

Forge warns that the combined mod/coremod JAR is unsigned. Verify its source before use. If startup stops before Forge load completion, a marker can trigger a warning on the next launch. Try SAFE or disable individual patches before retrying. Remove the JAR if the problem persists. The marker cannot repair a crash or a save.

## Repeatable comparison

The [SURVIVAL laboratory](lab/SURVIVAL.md) compares the filtered modpack alone, with PHANTOM and with SURVIVAL in disposable worlds. To compare two WATCHDOG exports use `python3 lab/compare.py before.json after.json`. Review workload and settings before interpreting any delta.

1. Use fresh copies of the same disposable save, identical mod versions, Java flags, heap, graphics settings and render distance. Record the CPU, GPU and pack version alongside each file.
2. Start with `patches=false` with `sampleStacks=false` and `extendedProfiling=false`. Stand at a fixed location facing the same machines. Let chunks settle and allow five minutes for JVM warm-up.
3. Record 60 seconds without pausing or changing windows. Repeat three times. Keep a copy of each JSON. Compare runs with matching entity, tile and chunk counts.
4. Restart with `patches=true` and SAFE. Repeat the same route or stationary workload, then repeat with BALANCED. Check the patch states in each file. Compare median run averages and p95/p99 times. Alternate run order to reduce thermal bias.
5. Use separate sampled runs to investigate expensive methods. Check machine outputs, energy, inventories and save reload behavior separately before drawing gameplay conclusions.

## Build

Use a JDK 8 installation and set `JAVA_HOME`. Run `./gradlew clean build` or `gradlew.bat clean build` on Windows. The output is `build/libs/celeronoverdrive-0.0.4.jar`. HTML test results are in `build/reports/tests/test/index.html`.

The first build downloads Gradle 8.10.2, public game and Forge artifacts, MCP SRG mappings, SpecialSource and compile/test libraries. The build checks pinned downloads and remaps local build copies into Forge's production namespace. It does not install Minecraft or package game classes. The game and development artifacts remain subject to their respective licenses.

[Architecture and metrics](docs/architecture.md) · [Compatibility](docs/compatibility.md) · [Tests](docs/tests.md) · [Roadmap](docs/roadmap.md)

[Changelog](CHANGELOG.md) · [Known limitations](docs/tests.md#known-limitations) · [Lab results](docs/survival/measurements.md)
