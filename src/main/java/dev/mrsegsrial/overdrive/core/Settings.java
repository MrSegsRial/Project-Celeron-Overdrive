package dev.mrsegsrial.overdrive.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Settings {
    public enum Profile { SAFE, BALANCED, OVERDRIVE, WAAAAAGH }
    public final Profile profile;
    public final boolean adapters, sampleStacks, extended, renderDiagnostics, heapWatch;
    public final int waterMotesPerTick;
    public final int benchmarkSeconds, sampleSeconds;
    private final Properties properties = new Properties();

    public Settings(Properties input) {
        properties.putAll(input);
        Profile selected;
        try {
            selected = Profile.valueOf(input.getProperty("profile", "SAFE").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            Bootstrap.LOG.warn("Unknown profile, using SAFE");
            selected = Profile.SAFE;
        }
        profile = selected;
        adapters = flag("adapters", true);
        extended = flag("extendedProfiling", false);
        renderDiagnostics = flag("renderDiagnostics",false);
        heapWatch = flag("heapWatch",false);
        waterMotesPerTick = seconds("waterMotesPerTick",16,256);
        sampleStacks = flag("sampleStacks", false);
        benchmarkSeconds = seconds("benchmarkSeconds", 60, 3600);
        sampleSeconds = seconds("sampleSeconds", 15, 120);
    }

    private int seconds(String key, int fallback, int limit) {
        try {
            int n = Integer.parseInt(properties.getProperty(key, "").trim());
            if (n >= 1 && n <= limit) return n;
        } catch (NumberFormatException ignored) { }
        if (properties.containsKey(key)) Bootstrap.LOG.warn("Invalid {}, using {}", key, fallback);
        return fallback;
    }

    private boolean flag(String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, Boolean.toString(fallback)).trim());
    }

    boolean permits(PatchRegistry.Patch p) {
        return profile.ordinal() >= p.minimum.ordinal() && flag("patch." + p.id, !ParticlePatch.ID.equals(p.id))
                && flag("patches", true);
    }

    static Settings read(Path directory) {
        Properties p = new Properties();
        try {
            Files.createDirectories(directory);
            Path file = directory.resolve("celeronoverdrive.properties");
            if (!Files.exists(file)) {
                try (InputStream in = Settings.class.getResourceAsStream("/celeronoverdrive.properties")) {
                    if (in == null) throw new IOException("Missing packaged defaults");
                    Files.copy(in, file);
                }
            }
            try (InputStream in = Files.newInputStream(file)) { p.load(in); }
        } catch (IOException | RuntimeException e) {
            Bootstrap.LOG.error("Configuration unavailable, disabling patches", e);
            p.clear();
            p.setProperty("patches", "false");
        }
        return new Settings(p);
    }
}
