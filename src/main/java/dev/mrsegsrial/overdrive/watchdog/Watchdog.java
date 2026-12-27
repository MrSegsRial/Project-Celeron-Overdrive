package dev.mrsegsrial.overdrive.watchdog;

import dev.mrsegsrial.overdrive.Compatibility;
import dev.mrsegsrial.overdrive.core.*;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.*;

public final class Watchdog {
    private final Compatibility compatibility;
    private final Series ticks = new Series(200), periods = new Series(200), frames = new Series(240);
    private long tickStart, lastTick, lastFrame, lastWorldRead;
    private Thread server, client;
    private long reduced;
    private int moteLimit;
    private Counts counts;
    private Benchmark run;
    private Sampler sampler;
    private Map<String,Integer> lastSamples;
    private volatile String message = "Idle";
    private volatile boolean exporting;

    public Watchdog(Compatibility compatibility) { this.compatibility = compatibility; }

    static final class Counts {
        final String scope;
        final int entities, tileEntities;
        final Integer chunks;
        Counts(String scope, int entities, int tiles, Integer chunks) {
            this.scope = scope;
            this.entities = entities;
            this.tileEntities = tiles;
            this.chunks = chunks;
        }

        static Counts server() {
            int entities = 0, tiles = 0, chunks = 0;
            for (WorldServer world : DimensionManager.getWorlds()) {
                entities += world.field_72996_f.size();
                tiles += world.field_147482_g.size();
                chunks += world.func_72863_F().func_73152_e();
            }
            return new Counts("local server, all loaded dimensions", entities, tiles, chunks);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public synchronized void beginTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        server = Thread.currentThread();
        tickStart = System.nanoTime();
        if (lastTick != 0) periods.add(tickStart - lastTick);
        lastTick = tickStart;
        if (sampler != null) sampler.activeTick = tickStart;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public synchronized void endTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || tickStart == 0) return;
        long now = System.nanoTime();
        if (sampler != null) sampler.activeTick = 0;
        long elapsed = now - tickStart;
        ticks.add(elapsed);
        if (lastWorldRead == 0 || now - lastWorldRead >= 1_000_000_000L) {
            counts = Counts.server();
            lastWorldRead = now;
        }
        if (run != null) {
            if (tickStart - run.started >= 0) run.tick(tickStart, elapsed);
            expire(now);
        }
        tickStart = 0;
    }

    // Called on the render thread only. Never inspect client worlds from a server event.
    public synchronized boolean renderSampleDue(long now) {
        return run!=null && run.rendering!=null && run.rendering.due(now);
    }

    public synchronized void renderSample(int entities, int particles) {
        if (run!=null && run.rendering!=null) run.rendering.sample(entities,particles);
    }

    public synchronized void frame(int entities, int tiles, long reduced, int limit) {
        this.reduced=reduced;
        moteLimit=limit;
        if (run!=null && run.rendering!=null) run.rendering.budget(reduced,limit);
        long now = System.nanoTime();
        client = Thread.currentThread();
        if (lastFrame != 0) frames.add(now - lastFrame);
        lastFrame = now;
        if (server == null && (lastWorldRead == 0 || now - lastWorldRead >= 1_000_000_000L)) {
            counts = new Counts("client dimension", entities, tiles, null);
            lastWorldRead = now;
        }
        if (run != null) {
            run.frame(now);
            expire(now);
        }
    }

    private void expire(long now) {
        if (now - run.deadline >= 0) finish("duration reached");
    }

    public synchronized String start(int seconds) {
        if (run != null || exporting) return status();
        if (seconds < 1 || seconds > 3600) return "Duration must be 1 to 3600 seconds";
        run = new Benchmark(seconds, counts, server, client, reduced);
        lastSamples = null;
        Settings s = Bootstrap.settings;
        if ((s.sampleStacks || s.extended) && server != null) {
            sampler = new Sampler(server, run.started + Math.min(s.sampleSeconds, seconds) * 1_000_000_000L, s.extended);
            sampler.start();
        }
        Bootstrap.LOG.info("Benchmark started for {} seconds", seconds);
        return status();
    }

    public synchronized String toggle() {
        return run == null ? start(Bootstrap.settings.benchmarkSeconds) : finish("manual stop");
    }

    public synchronized String finish(String reason) {
        if (run == null) return "No active benchmark";
        Map<String,Object> details = null;
        if (sampler != null) {
            sampler.interrupt();
            details = sampler.details();
            lastSamples = sampler.snapshot();
            sampler = null;
        }
        Benchmark complete = run;
        run = null;
        complete.end(counts, lastSamples, details, reason);
        message = "Saving report...";
        exporting = true;
        // Bound pending exports to one. Only immutable snapshots cross to this thread.
        Thread writer = new Thread(() -> {
            try {
                message = "Saved " + complete.write(compatibility);
                Bootstrap.LOG.info(message);
            } catch (Exception e) {
                message = "Report failed. Check log";
                Bootstrap.LOG.error(message, e);
            } finally { exporting = false; }
        }, "WATCHDOG export");
        writer.setDaemon(false);
        writer.start();
        return message;
    }

    public synchronized String status() {
        if (run == null) return message;
        return "Recording " + Math.max(0, (run.deadline - System.nanoTime() + 999999999) / 1000000000) + "s left";
    }

    public synchronized void disconnect() {
        finish("world closed");
        ticks.clear();
        periods.clear();
        frames.clear();
        server = client = null;
        counts = null;
        reduced=moteLimit=0;
        lastSamples = null;
        tickStart = lastTick = lastFrame = lastWorldRead = 0;
    }

    private static String number(Double value) {
        return value == null ? "--" : String.format(Locale.ROOT, "%.1f", value);
    }

    private static String percentiles(Series.Stats s) {
        return s == null ? "--" : number(s.p50Ms) + " / " + number(s.p95Ms) + " / " + number(s.p99Ms);
    }

    private static String value(Object v) { return v == null ? "--" : v.toString(); }

    public synchronized List<String> display(int fps) {
        Series.Stats ms = ticks.snapshot(true);
        Memory memory = new Memory();
        List<String> lines = new ArrayList<>();
        lines.add("OVERDRIVE  /  " + Bootstrap.settings.profile + "    " + (run != null ? status() : "WATCHDOG"));
        if (run == null && !"Idle".equals(message)) lines.add(message);
        lines.add("FPS " + fps + "   avg " + number(frames.recentRate()) + "   TPS " + number(periods.recentRate()));
        lines.add("MSPT " + (ms == null ? "--" : number(ms.meanMs)));
        lines.add("ms p50 / p95 / p99");
        lines.add("Frame  " + percentiles(frames.snapshot(true)));
        lines.add("Tick     " + percentiles(ms));
        lines.add("Heap " + (memory.usedBytes >> 20) + " / " + (memory.maxBytes >> 20) + " MiB");
        lines.add("GC " + value(memory.gcCount) + " collections   " + value(memory.gcMillis) + " ms");
        if (counts != null) {
            lines.add((server == null ? "Client" : "Server") + " entities " + counts.entities
                    + "   tiles " + counts.tileEntities + "   chunks " + value(counts.chunks));
        }
        if (moteLimit>0) lines.add("Water motes " + moteLimit + "/tick   reduced " + reduced);
        Map<PatchRegistry.State,Integer> totals = Benchmark.patchCounts(Bootstrap.registry.snapshot());
        lines.add("Applied " + totals.get(PatchRegistry.State.APPLIED) + "   skipped " + totals.get(PatchRegistry.State.SKIPPED)
                + "   disabled " + totals.get(PatchRegistry.State.DISABLED) + "   failed " + totals.get(PatchRegistry.State.FAILED));
        Map<String,Integer> samples = sampler == null ? lastSamples : sampler.snapshot();
        if (samples != null && !samples.isEmpty()) {
            lines.add("Server stack hits (estimates)");
            int n = 0;
            for (Map.Entry<String,Integer> entry : samples.entrySet()) {
                String key = entry.getKey();
                int separator = key.lastIndexOf('.', key.lastIndexOf('.') - 1);
                String label = key.substring(separator + 1);
                if (label.length() > 44) label = "..." + label.substring(label.length() - 41);
                lines.add(entry.getValue() + "  " + label);
                if (++n == 3) break;
            }
        }
        return lines;
    }
}
