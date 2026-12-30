# Architecture

## Startup and registration

Forge discovers `core.Bootstrap` through the manifest. The loading plugin is sorted after the Forge deobfuscation transformer and excludes its own core package. It reads configuration before patching, writes a best-effort startup marker, then publishes a registry. Calls made before the registry is ready return the original bytes. A missed target stays SKIPPED. Forge load completion clears the marker, even if a later world load fails.

`Overdrive` owns the ordinary mod lifecycle. Construction registers eligible adapters before Mekanism construction. The optional Forge ordering rule does not require Mekanism. Pre-initialization records Forge's active mod IDs and versions, checks optional resource markers without loading their classes, registers WATCHDOG, and delegates keys and rendering to a client-only proxy. Server startup registers the command. World closure clears rolling data and stops recording.

### Patch extension points

Implement `PatchRegistry.Patch` with a unique ID, engine, minimum profile, fully qualified target, method descriptor and compatibility requirements. Register early vanilla targets in bootstrap. Implement `verifiedTransform` on a private parse of the input. Reject unknown versions, altered data flow or conflicting instructions by returning null. Emit new bytes only after all checks pass. Include a negative fixture and differential test before enabling the patch.

Each class lookup dispatches only matching patches. The registry records DISABLED for policy vetoes, SKIPPED for absent or incompatible targets, FAILED for exceptions or linkage errors and APPLIED after a verified transformation returns. Failures retain the last accepted byte array. APPLIED describes this transformer's output. A later transformer or JVM verification can still fail. There is no automatic rollback of other coremods.

The engine enum separates NEURON (AI and paths), CHRONOS (tick and idle work), FORGEHEART (machines and networks), SPECTRE (rendering), VOID (allocation), HORIZON (chunks and generation) and WATCHDOG (diagnostics). New engines use the same patch contract. VOID, CHRONOS, SPECTRE and FORGEHEART supply transformations. WATCHDOG uses Forge events.

### Optional adapters

`Adapters.define(id)` creates an inactive definition. Add an exact tested version with `support(id, version, factory)`. Keep foreign references inside the lazily constructed adapter and out of its factory signature. The registry calls the supplier only after enabled, presence and version checks. Implement `Adapter.register` to add independently verified patches. Registration works only for classes that load later. It cannot patch already loaded content. An adapter registration alone contributes zero applied patches.

## Measurement boundaries

- One shared monitor protects timing data across client and integrated server. The server thread reads loaded lists and chunk provider counts once per second across loaded dimensions. A remote client reads only its own world lists. There is no asynchronous game access.
- MSPT spans the highest-priority START callback to the lowest-priority END callback. This excludes sleep and work outside Forge's brackets. TPS is the reciprocal of mean tick-start spacing. Scheduling jitter and catch-up bursts can produce values above 20. A paused game can skew intervals.
- Current FPS uses Minecraft's debug counter. Average FPS uses render END intervals while a world is present. These intervals include stalls and frame limiting. They do not measure GPU time.
- Live rates cover 200 server intervals or 240 frame intervals. The HUD refreshes text twice per second when visible. Benchmark means include all recorded intervals. Nearest-rank percentiles use at most the latest 8,192 values per time series. Two events are needed for an interval. The first callback at or after the requested deadline closes the run. Reported elapsed time can exceed the request.
- Runtime supplies used, committed and maximum heap bytes. GC MXBeans supply cumulative counts and milliseconds. The report also includes deltas. A missing or decreasing counter yields null for its delta. Collections are never forced.
- Optional sampling checks the active server tick every 50–80 ms on a daemon. It ignores samples spanning a tick boundary. It prefers an entity or tickable update frame by SRG method name and otherwise records the first eligible method. Attribution is by declaring class. Shared base implementations, native waits and short methods limit interpretation. At most 128 distinct keys plus overflow are retained. Hit counts estimate relative frequency, never exact cost. An empty map means no attributable hits. Null means no sampling session.
- The exporter accepts a single pending report. It serializes captured data, environment metadata and patch states to a temporary file on a worker before moving it into place. Reports include installed mod IDs and versions, which users should review before sharing.

## Read-only enum loops

For the new targets, EnumReads hashes the SRG method after Forge changes. ASM reads without debug records and frames, then writes the one method into a fresh class writer so the digest is independent of the input constant pool layout. A second full parse preserves frames and debug metadata during rewriting. Unknown method bodies, field collisions, ambiguous calls and unrecognized versions are rejected. Each verified call becomes a private static final field read of the same array type. Initialization captures one values() copy per site. For MachineType the assignment follows enum construction. Only the original audited loop or length instruction reads the array. There is no public accessor or mutation path in the patch.

The original EnumFacing transformations keep their separate instruction checks. No transformer edits a JAR on disk. Changes by later coremods, reflective enum extension after initialization or class initialization cycles introduced by other mods remain risks.

## WATCHDOG schema 2

The JSON retains Awakening timing fields. Additions are optional and should be read by name.

- Server and client allocation bytes per second use HotSpot thread counters at recording endpoints, when enabled. The probe leaves JVM settings untouched. This covers two specific threads at most and excludes workers. It measures cumulative allocations, including garbage. Linux VmRSS snapshots include native and resident heap pages.
- gcPauses uses the last 256 Java 8 Serial or Parallel GC duration notifications. Concurrent collectors are excluded. Millisecond resolution, late notifications and pauses overlapping a recording boundary limit precision. Empty distributions are null. GC count and time deltas remain available independently. Listeners are removed on finish.
- Extended sampling groups the innermost recognized update frame by declaring class. The tickable method is also used by some non-tile classes. Package ownership is accepted only for exact Forge package matches. Ambiguous and unattributed hits are distinct. Sampling retains at most 128 keys plus overflow per histogram. The ownership index lasts one recording. captureAttempts includes discarded traces and stackCaptureWallMs includes scheduling delay inside stack acquisition. It excludes classification, rendering, export and indirect disruption to the game.
- The laboratory uses a separate observer so workloads without WATCHDOG are measurable at the same event boundaries. Never deploy that observer in a normal instance.

## Phantom rendering and WATCHDOG schema 3

The client proxy resets its optional motes budget on world changes. A guarded queue call passes all effects through unchanged except the exact vanilla underwater particle class. The decision occurs after construction. It saves queue and update work for rejected effects but cannot avoid their construction. Foreign-thread insertions bypass the policy. There is no world access from a worker. At each client tick the admission count resets. Two consecutive one-second mean frame intervals above 50 ms lower the maximum by one step. Two below 33 ms increase it. A step is one eighth of the configured cap rounded down, at least one. The cap stays between one and the configured ceiling. Neutral windows reset pressure. Long gaps discard the window. Frame caps and pauses may influence this heuristic.

With renderDiagnostics enabled during recording, WATCHDOG samples the existing RenderGlobal debug entity count and active particle queue count at most twice per second. Modded or missing counter formats are unavailable. Entity counts are the game's statistic and can include weather effects. They do not measure draw calls. No per-object callbacks are added for measurement. Mote reductions are differences between client frame snapshots. CPU time comes from JVM thread counters at recording endpoints and includes non-render work on the client thread. No GPU queries or synchronous readbacks are issued. Unmeasured GPU time, tile calls, culled objects and chunk rebuilds remain null. The rendering section is null when disabled or on a dedicated server. Older timing fields are preserved.

## SURVIVAL recording extension

HEAPWATCH adds an optional object to schema 3. With the switch off the object is null. When enabled, the existing recording lock serializes the first heap reading and subsequent checks from frames or ticks at least one second apart. Only maxima and counts survive. The listener receives collector snapshots from the existing probe and sums heap pools by name. Missing pools yield null. The last major sample requires an “end of major GC” notification. Neither snapshot proves reachability of every byte. Count and summed duration use every accepted notification, independent of the bounded percentile window. A JVM without supported notification emitters keeps pause statistics unavailable. No extra timer, log stream, stack sampling or forced collection is required.
