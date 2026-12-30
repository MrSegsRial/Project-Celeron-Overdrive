# Reproduce SURVIVAL

Use Linux, Python 3.9+, a Java 8 JDK with ThreadMXBean allocation counters, Gradle wrapper, taskset and a working display. Only run the observers in throwaway directories. They set blocks, change gamerules and stop the process. Never install an observer in a normal instance.

1. From the repository root run `./gradlew build labJar` and `sh lab/client/survival.sh`. Keep both observer JARs unchanged between trials. Lab archives can have different timestamps when rebuilt locally. The production JAR is built separately.
2. Set `MC` to your local lab installation. In `$MC/f59` place the licensed Minecraft server as `minecraft_server.1.12.2.jar`, Forge `forge-1.12.2-14.23.5.2859-universal.jar` and its manifest Class-Path libraries under `libraries/` in Maven layout. If you accept the Minecraft EULA, use your own accepted `eula.txt` here. The fixture refuses to start without it. Only loopback port 25569 is used.
3. For graphical trials use the licensed 1.12.2 `$MC/client.jar`, `$MC/cli/` containing the listed Minecraft libraries, extracted Linux LWJGL and JInput libraries in `$MC/natives/`, and the 1.12 asset index under `$MC/assets/indexes/`. The tested lab had no downloaded asset objects. It used the client JAR resources, local integrated world, no online services, Xvfb 1280×800×24, Mesa llvmpipe and null audio. Supply a working DISPLAY, for example start `Xvfb :97 -screen 0 1280x800x24 -nolisten tcp` then export `DISPLAY=:97 ALSOFT_DRIVERS=null`. The launcher is an offline test fixture. Use a normal licensed launcher for gameplay.
4. Set `PACK` to a directory with three JAR-only subfolders named `server`, `client` and `optifine`. Use the corresponding [inventory](../docs/survival/pack.json). The last is a copy of client plus the exact [OptiFine prerelease](../docs/survival/optifine.json). Leave out Celeron Overdrive, Mekanism, Galacticraft, Ender IO and EnderCore. Every launch gets new config files. Keep the originals untouched.
5. Set `PHANTOM` to the absolute path to the previously compiled `celeronoverdrive-0.0.3.jar` from v0.0.3-rc.1. Its SHA-256 is `dac7d00804f45b5176e1628f05564e40835726468075885fe5cae7f22dfea9d9`. Use the 0.0.4 build in `build/libs`. Set `OUT` to a new writable directory outside the repo. Use the same JVM environment on every run.

```sh
set -e
for side in server client optifine; do
    python3 lab/survival_verify.py "$PACK/$side" "$side" --installation "$MC"
done
for trial in 1 2 3; do
    case "$trial" in
        1) cases=ABC ;;
        2) cases=BCA ;;
        3) cases=CAB ;;
    esac
    taskset -c 0,1 python3 lab/survival.py "$MC/f59" "$PACK/server" "$PHANTOM" "$OUT/server" --trial "$trial" --cases "$cases"
    for side in client optifine; do
        taskset -c 0,1 python3 lab/survival.py "$MC" "$PACK/$side" "$PHANTOM" "$OUT/$side" --trial "$trial" --cases "$cases" --client
    done
done
python3 lab/survival_logs.py "$OUT/server" "$OUT/client" "$OUT/optifine"
python3 lab/survival_compare.py "$OUT" >"$OUT/measurements.md"
```

The case order rotates within each environment. The original trials were interleaved across environments as builds became available. Avoid other CPU-intensive jobs. Each run uses a new JVM, its own seed-731081 Superflat save, defaults plus the explicit options in the launch scripts, and the same fixtures for every group. Results are never overwritten after a successful run. Review failed launch logs locally before retrying. Only JSON and GC logs are needed for the comparison. Run the last command on a writable copy of the published data to regenerate tables.

## Separate profiling run

With a JFR-capable Corretto 8 JDK run the following after completing timed comparisons. Keep the raw recording private because it can contain paths and environment information.

```sh
sh lab/client/survey.sh
taskset -c 0,1 python3 lab/survival.py "$MC" "$PACK/optifine" "$PHANTOM" "$OUT/survey" --client --survey --cases C
```

The extra fixture requests an integrated scene with 32 AE2 drives and 32 HBM electric furnaces. Verify both fill responses. It enables OVERDRIVE, the water mote switch, HEAPWATCH, render counters and stack sampling, then requests a 10-second recording. It is excluded from A/B/C. Rendering an idle machine is a different workload from processing recipes. Do not use JFR sampling counts as directly measured bytes or timings.

```sh
jfr print --stack-depth 32 --events jdk.ExecutionSample,jdk.ObjectAllocationInNewTLAB,jdk.ObjectAllocationOutsideTLAB "$OUT/survey/survey1.jfr" | python3 lab/survey_samples.py >"$OUT/survey/samples.json"
```

The reader counts the innermost matching package on sampled stacks for the two game threads over the entire JVM lifetime, including startup. New-TLAB events sample allocations at buffer refills. Outside-TLAB events cover allocations made outside a thread-local buffer. Both are biased toward specific allocation patterns. A missing prefix can reflect sampling or inlining. Other threads, GPU work and native allocations are outside these histograms.

In this Java 8 recording, thread 1 kept its original JFR name `main` even when the game’s log named it Client thread. The reader keeps the recorded thread name. If a comparison fails, preserve the rejected JSON, GC file and stdout separately before repeating with the same input files. Never mix results with different observer hashes. If a rebuild changes lab timestamps, keep using the saved observer from the beginning of that series or start a new series.
