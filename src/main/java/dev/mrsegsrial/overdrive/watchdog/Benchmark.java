package dev.mrsegsrial.overdrive.watchdog;

import com.google.gson.GsonBuilder;
import dev.mrsegsrial.overdrive.Compatibility;
import dev.mrsegsrial.overdrive.core.*;
import net.minecraftforge.common.ForgeVersion;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

final class Benchmark {
    private final Series frames = new Series(8192), ticks = new Series(8192), periods = new Series(1);
    private final Map<String,Object> data = new LinkedHashMap<>();
    final long started, deadline;
    private final Memory before = new Memory();
    private long lastFrame, lastTick;

    Benchmark(int seconds, Watchdog.Counts counts) {
        data.put("requestedSeconds", seconds);
        data.put("startEpochMillis", System.currentTimeMillis());
        data.put("heapStart", before);
        data.put("worldStart", counts);
        started = System.nanoTime();
        deadline = started + seconds * 1_000_000_000L;
    }

    void frame(long now) {
        if (lastFrame != 0) frames.add(now - lastFrame);
        lastFrame = now;
    }

    void tick(long start, long duration) {
        if (lastTick != 0) periods.add(start - lastTick);
        lastTick = start;
        ticks.add(duration);
    }

    void end(Watchdog.Counts counts, Map<String,Integer> samples, String reason) {
        data.put("elapsedSeconds", (System.nanoTime() - started) / 1e9);
        data.put("stopReason", reason);
        Memory after = new Memory();
        data.put("worldEnd", counts);
        data.put("heapEnd", after);
        data.put("gcCountDelta", Memory.delta(after.gcCount, before.gcCount));
        data.put("gcMillisDelta", Memory.delta(after.gcMillis, before.gcMillis));
        data.put("averageFps", frames.rate());
        data.put("frameIntervals", frames.snapshot(false));
        data.put("averageTps", periods.rate());
        data.put("serverTickDurations", ticks.snapshot(false));
        data.put("estimatedServerStackHits", samples);
        data.put("measurementNotes", "Null = unavailable. Frame and tick rates use complete event intervals. "
                + "MSPT spans Forge server START to END. Percentiles use the most recent percentileWindow values. "
                + "Stack hits are samples, not durations. World counts refresh once per second.");
    }

    static Map<PatchRegistry.State,Integer> patchCounts(List<PatchRegistry.Entry> entries) {
        Map<PatchRegistry.State,Integer> totals = new EnumMap<>(PatchRegistry.State.class);
        for (PatchRegistry.State state : PatchRegistry.State.values()) totals.put(state, 0);
        for (PatchRegistry.Entry entry : entries) totals.put(entry.state, totals.get(entry.state) + 1);
        return totals;
    }

    String write(Compatibility compatibility) throws IOException {
        data.put("minecraft", ForgeVersion.mcVersion);
        data.put("forge", ForgeVersion.getVersion());
        data.put("java", System.getProperty("java.version"));
        data.put("profile", Bootstrap.settings.profile);
        data.put("stackSamplingRequested", Bootstrap.settings.sampleStacks);
        data.put("sampleLimitSeconds", Bootstrap.settings.sampleSeconds);
        data.put("environment", compatibility);
        List<PatchRegistry.Entry> entries = Bootstrap.registry.snapshot();
        data.put("patches", entries);
        data.put("patchCounts", patchCounts(entries));
        Path dir = Bootstrap.reports;
        Files.createDirectories(dir);
        String name = "watchdog-" + data.get("startEpochMillis") + ".json";
        Path output = dir.resolve(name);
        Path temp = Files.createTempFile(dir, "watchdog-", ".tmp");
        try {
            try (Writer out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(data, out);
            }
            Files.move(temp, output);
        } finally { Files.deleteIfExists(temp); }
        return name;
    }
}
