# Architecture

## Startup and registration

Forge discovers `core.Bootstrap` through the manifest. The loading plugin is sorted after the Forge deobfuscation transformer and excludes its own core package. It reads configuration before patching, writes a best-effort startup marker, then publishes a registry. Calls made before the registry is ready return the original bytes. A missed target stays SKIPPED. Forge load completion clears the marker, even if a later world load fails.

`Overdrive` owns the ordinary mod lifecycle. Pre-initialization records Forge's active mod IDs and versions, checks optional resource markers without loading their classes, installs adapters, registers WATCHDOG, and delegates keys and rendering to a client-only proxy. Server startup registers the command. World closure clears rolling data and stops recording.

### Patch extension points

Implement `PatchRegistry.Patch` with a unique ID, engine, minimum profile, fully qualified target, method descriptor and compatibility requirements. Register early vanilla targets in bootstrap. Implement `verifiedTransform` on a private parse of the input. Reject unknown versions, altered data flow or conflicting instructions by returning null. Emit new bytes only after all checks pass. Include a negative fixture and differential test before enabling the patch.

Each class lookup dispatches only matching patches. The registry records DISABLED for policy vetoes, SKIPPED for absent or incompatible targets, FAILED for exceptions or linkage errors and APPLIED after a verified transformation returns. Failures retain the last accepted byte array. APPLIED describes this transformer's output. A later transformer or JVM verification can still fail. There is no automatic rollback of other coremods.

The engine enum separates NEURON (AI and paths), CHRONOS (tick and idle work), FORGEHEART (machines and networks), SPECTRE (rendering), VOID (allocation), HORIZON (chunks and generation) and WATCHDOG (diagnostics). New engines use the same patch contract. Only VOID ships transformations. WATCHDOG uses Forge events.

### Optional adapters

`Adapters.define(id)` creates an inactive definition. Add an exact tested version with `support(id, version, factory)`. Keep foreign references inside the lazily constructed adapter and out of its factory signature. The registry calls the supplier only after enabled, presence and version checks. Implement `Adapter.register` to add independently verified patches. Pre-init registration works only for classes that load later. It cannot patch already loaded content. An adapter registration alone contributes zero applied patches.

## Measurement boundaries

- One shared monitor protects timing data across client and integrated server. The server thread reads loaded lists and chunk provider counts once per second across loaded dimensions. A remote client reads only its own world lists. There is no asynchronous game access.
- MSPT spans the highest-priority START callback to the lowest-priority END callback. This excludes sleep and work outside Forge's brackets. TPS is the reciprocal of mean tick-start spacing. Scheduling jitter and catch-up bursts can produce values above 20. A paused game can skew intervals.
- Current FPS uses Minecraft's debug counter. Average FPS uses render END intervals while a world is present. These intervals include stalls and frame limiting. They do not measure GPU time.
- Live rates cover 200 server intervals or 240 frame intervals. The HUD refreshes text twice per second when visible. Benchmark means include all recorded intervals. Nearest-rank percentiles use at most the latest 8,192 values per time series. Two events are needed for an interval. The first callback at or after the requested deadline closes the run. Reported elapsed time can exceed the request.
- Runtime supplies used, committed and maximum heap bytes. GC MXBeans supply cumulative counts and milliseconds. The report also includes deltas. A missing or decreasing counter yields null for its delta. Collections are never forced.
- Optional sampling checks the active server tick every 50–80 ms on a daemon. It ignores samples spanning a tick boundary. It prefers an entity or tickable update frame by SRG method name and otherwise records the first eligible method. Attribution is by declaring class. Shared base implementations, native waits and short methods limit interpretation. At most 128 distinct keys plus overflow are retained. Hit counts estimate relative frequency, never exact cost. An empty map means no attributable hits. Null means no sampling session.
- The exporter accepts a single pending report. It serializes captured data, environment metadata and patch states to a temporary file on a worker before moving it into place. Reports include installed mod IDs and versions, which users should review before sharing.
