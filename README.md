# Celeron Overdrive · 0.0.1 Awakening

**NO CYCLE WASTED. NO BYTE SPARED.**

A standalone Java 8 mod for Minecraft 1.12.2 with Forge 14.23.5.2860. WATCHDOG measures local performance. Two small, independently guarded patches remove array copies inside vanilla direction lookups. The project targets low-memory industrial packs, including 4 GB machines with a Celeron N4020. Performance on that hardware has not been established.

## Install

1. Back up your saves and use a disposable world for testing. Install the exact Forge build above.
2. Place `celeronoverdrive-0.0.1.jar` in the instance's `mods/` directory. Remove older copies. No content mods are required.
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

| Minimum profile | Patch | Behavior |
| --- | --- | --- |
| SAFE (default) | `void.facing_random` | Avoid two enum array copies per random direction choice |
| BALANCED | `void.facing_vector` | Also avoid one array copy in the client vector lookup |
| OVERDRIVE | — | Same eligible set as BALANCED in 0.0.1 |
| WAAAAAGH | — | Explicit experimental tier. No experimental code ships in this version |

A profile makes a patch eligible. Set `patch.void.facing_random=false` or `patch.void.facing_vector=false` to veto one, or `patches=false` to keep only the diagnostics. `adapters=false` disables integration registration. No third-party performance patches are active in this release.

Set `benchmarkSeconds` for F9 or the command default. Optional `sampleStacks=true` samples the local server during a recording for at most `sampleSeconds` (1–120, default 15). Stack collection can slow the game. Leave it off when measuring frame rates. The overlay uses `--` and JSON uses `null` for unavailable values.

Forge warns that the combined mod/coremod JAR is unsigned. Verify its source before use. If startup stops before Forge load completion, a marker can trigger a warning on the next launch. Try SAFE or disable individual patches before retrying. Remove the JAR if the problem persists. The marker cannot repair a crash or a save.

## Repeatable comparison

1. Use fresh copies of the same disposable save, identical mod versions, Java flags, heap, graphics settings and render distance. Record the CPU, GPU and pack version alongside each file.
2. Start with `patches=false` and `sampleStacks=false`. Stand at a fixed location facing the same machines. Let chunks settle and allow five minutes for JVM warm-up.
3. Record 60 seconds without pausing or changing windows. Repeat three times. Keep a copy of each JSON. Compare runs with matching entity, tile and chunk counts.
4. Restart with `patches=true` and SAFE. Repeat the same route or stationary workload, then repeat with BALANCED. Check the patch states in each file. Compare median run averages and p95/p99 times. Alternate run order to reduce thermal bias.
5. Use separate sampled runs to investigate expensive methods. Check machine outputs, energy, inventories and save reload behavior separately before drawing gameplay conclusions.

## Build

Use a JDK 8 installation and set `JAVA_HOME`. Run `./gradlew clean build` or `gradlew.bat clean build` on Windows. The output is `build/libs/celeronoverdrive-0.0.1.jar`. HTML test results are in `build/reports/tests/test/index.html`.

The first build downloads Gradle 8.10.2, public game and Forge artifacts, MCP SRG mappings, SpecialSource and compile/test libraries. The build checks pinned downloads and remaps local build copies into Forge's production namespace. It does not install Minecraft or package game classes. The game and development artifacts remain subject to their respective licenses.

[Architecture and metrics](docs/architecture.md) · [Compatibility](docs/compatibility.md) · [Tests](docs/tests.md) · [Roadmap](docs/roadmap.md)
