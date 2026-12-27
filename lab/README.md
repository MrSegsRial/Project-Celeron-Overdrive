# Phantom laboratory

The independent Forge observer belongs only in disposable test instances. Never install it in a pack. It places blocks, resets the empty-world idle counter, measures ticks and shuts the server down. The Gradle mod JAR excludes this source set. The Python runner creates fresh temporary instances, binds loopback, uses a fixed seed and removes the test worlds after collecting results.

## Reproduce

Use Linux, Python 3.9+, JDK 8 HotSpot and the exact Forge 14.23.5.2860 server installation with its universal JAR, libraries directory, vanilla server JAR and an already accepted eula.txt. Obtain both earlier JARs by building tags v0.0.1 and v0.0.2 in a separate checkout. Run from the repository root.

```sh
./gradlew clean build labJar
python3 lab/run.py /path/to/forge /path/to/celeronoverdrive-0.0.1.jar results --reclamation /path/to/celeronoverdrive-0.0.2.jar --heaps 2048 --cases ABCDEFGH
python3 lab/compare.py results > comparison.json
python3 lab/compare.py first-watchdog.json second-watchdog.json
```

Use a new output directory each time. The runner refuses to overwrite completed observations. Each JVM runs in sequence. Repeat with reversed order and independent processes before inferring a CPU change. Omit --heaps to test both 1536 and 2048 MiB. Keep the machine otherwise idle and use the same JVM options. Heap flags describe JVM limits, not physical RAM. Java 8 can report a lower usable maximum.

| Case | Code under test |
| --- | --- |
| A | Forge plus observer only |
| B | 0.0.3 with patches=false |
| C | 0.0.1 SAFE |
| D | 0.0.2 SAFE |
| E | 0.0.3 SAFE |
| F | 0.0.3 BALANCED |
| G | 0.0.3 OVERDRIVE |
| H | G with water motes enabled (no client in server runs) |
| I / J | F minus equipment / facing vector, respectively |
| K / L | E minus raw light / light removal, respectively |

The harness sets the JVM processor count to two. It does not simulate any specific processor. All server frame metrics are null. WATCHDOG can record client frame intervals separately.

## What the workload does

The Superflat world uses seed 731081. Each lane has a loaded iron furnace and a downward hopper containing five full stacks of cobblestone above a dispenser. Every fifth lane also has an armor stand and a lamp with a redstone block switched every ten ticks. Counts rise from 100 to 500 to 1,000 lanes. Existing machines keep working across stages. There are 3,000 tiles at the largest vanilla size.

Each stage has 60 warm-up ticks and two consecutive 80-tick windows. These are repeated observations in one process. The observer measures the same START/END event boundaries in all cases, including pulse work. Setup and end-of-window checks are outside measured durations. Allocation deltas use HotSpot's server-thread counters. The exported raw arrays preserve tick order. TPS uses elapsed time between tick starts, so catch-up can exceed 20. Percentiles use nearest rank. The observer checks the exact ingot and transfer count by lane age, item conservation, the output item, remaining burn and progress states. The comparison rejects differing counts, configurations, versions of extra mods or state digests. It does not compare every byte in the save.

The idle counter reset is necessary because WorldServer otherwise suspends tile updates after 300 playerless ticks. This test-only call never runs in the distributable.

## Optional technology test

```sh
python3 lab/run.py /path/to/forge /path/to/old.jar mek-on --heaps 1536 --cases F --tech --reload --extra /path/to/Mekanism-1.12.2-9.8.3.390.jar
python3 lab/run.py /path/to/forge /path/to/old.jar mek-off --heaps 1536 --cases F --tech --setting patch.forgeheart.mek_types=false --extra /path/to/Mekanism-1.12.2-9.8.3.390.jar
```

The fixture charges one Energized Smelter per lane to 20,000 J at each stage start. Each smelter must use 50 J per tick, consume one ore per 200 ticks and produce iron. The reload check reopens the same save before the first new tick. The lookup probe compares all three machine blocks plus null with metadata -2 through 17 against the ordered constants. It then measures six 200,000-call batches through a typed method handle, discarding two warm-ups. Each stored triplet contains elapsed nanoseconds, allocated bytes and a checksum. Keep these isolated costs separate from the world benchmark. Check application logs before comparing.

The optional mixed fixture also recognizes GregTech CEu and AE2. Include their matching dependencies when testing. The lab uses reflection for optional test setup. No third-party JARs, libraries or world files are distributed here.


## Phantom measurements

For the short server matrix append `--jvm=-XX:TieredStopAtLevel=1 --jvm=-Dlab.warm=10 --jvm=-Dlab.length=30` with `--heaps 1536 --cases AEFIJDKLBCGH`. There are two 30-tick windows per size. Only the first 100 lanes reach smelting completion at the last checkpoint. Burn time, progress, held equipment, hopper transfers and a 3×3×3 block light digest around every lamp are checked. The full-length technology run uses 2048 MiB and the tier flag alone. Use case F with --tech --reload and the four JARs listed in docs/compatibility.md. A save can include queued catch-up ticks after the last measurement. Compare beforeSave against reloaded.

Run `sh lab/adapter/check.sh /path/to/ae2.jar` with JDK 8 after building. It reads the local CableBusTESR method, transforms a copy and uses isolated class loaders with test doubles for the game and part callbacks. The mask covers presence and dynamic flags for each of six sides. The allocation trip through the loop uses alternating variants, one discarded batch per variant, then four measured batches each.

Run `sh lab/client/build.sh` after building to produce build/lab/particles.jar. Install only in a disposable singleplayer test instance. It queues 96 vanilla suspended particles per unpaused client tick. In air they expire on update. It exercises queue pressure, not a natural underwater scene. Use the same save copy, camera, cap and settings for each run. Record F9 with renderDiagnostics=true and toggle the water patch between restarts. Remove the fixture before ordinary play. The client fixture, server observer and local third-party code are excluded from the mod JAR.
