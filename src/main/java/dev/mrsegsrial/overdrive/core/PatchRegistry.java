package dev.mrsegsrial.overdrive.core;

import java.util.*;

public final class PatchRegistry {
    public enum Engine { NEURON, CHRONOS, FORGEHEART, SPECTRE, VOID, HORIZON, WATCHDOG }
    public enum State { APPLIED, SKIPPED, DISABLED, FAILED }

    public abstract static class Patch {
        public final String id, target, method, requirement;
        public final Engine engine;
        public final Settings.Profile minimum;
        protected Patch(String id, Engine engine, Settings.Profile minimum, String target,
                        String method, String requirement) {
            this.id = id;
            this.engine = engine;
            this.minimum = minimum;
            this.target = target;
            this.method = method;
            this.requirement = requirement;
        }
        // Verify first. Return null to decline. Never edit the input buffer.
        protected abstract byte[] verifiedTransform(byte[] input) throws Exception;
    }

    public static final class Entry {
        public final String id, target, method, requirement;
        public final Engine engine;
        public final Settings.Profile minimum;
        public final State state;
        public final String reason;

        private Entry(Patch p, State state, String reason) {
            id = p.id;
            engine = p.engine;
            target = p.target;
            method = p.method;
            requirement = p.requirement;
            minimum = p.minimum;
            this.state = state;
            this.reason = reason;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private final Map<String, List<Patch>> targets = new HashMap<>();
    private final Settings settings;

    public PatchRegistry(Settings settings) { this.settings = settings; }

    public synchronized void register(Patch p) {
        if (entries.containsKey(p.id)) throw new IllegalArgumentException("Duplicate patch " + p.id);
        if (!settings.permits(p)) {
            record(p, State.DISABLED, "profile or configuration");
            return;
        }
        record(p, State.SKIPPED, "target not observed");
        targets.computeIfAbsent(p.target, key -> new ArrayList<>()).add(p);
    }

    private void record(Patch p, State state, String reason) {
        entries.put(p.id, new Entry(p, state, reason));
    }

    // G6 pre1 supplies deltas for these two classes. Lookup at transform time
    // because LaunchWrapper can add tweakers after our core plugin starts.
    static boolean optiFineOverlap(String name, ClassLoader loader) {
        String delta;
        if ("net.minecraft.client.renderer.BlockModelRenderer".equals(name)) delta="bvo";
        else if ("net.minecraft.client.particle.ParticleManager".equals(name)) delta="btg";
        else return false;
        return loader.getResource("optifine/OptiFineClassTransformer.class") != null
                && loader.getResource("patch/"+delta+".class.xdelta") != null;
    }

    public synchronized byte[] transform(String name, byte[] input) {
        List<Patch> matching = targets.get(name);
        if (matching == null || input == null) return input;
        for (Patch p : matching) {
            try {
                if (p.engine==Engine.SPECTRE && optiFineOverlap(name, getClass().getClassLoader())) {
                    record(p, State.SKIPPED, "OptiFine delta for "+name);
                    Bootstrap.LOG.info("Skipping {} due to OptiFine delta for {}", p.id, name);
                    continue;
                }
                byte[] result = p.verifiedTransform(input);
                if (result == null) {
                    record(p, State.SKIPPED, "incompatible target or overlapping change");
                    Bootstrap.LOG.warn("Skipping {}. Expected {} {}", p.id, p.method, p.requirement);
                } else {
                    input = result;
                    record(p, State.APPLIED, "verified");
                    Bootstrap.LOG.info("Applied {}", p.id);
                }
            } catch (Exception | LinkageError e) {
                record(p, State.FAILED, e.toString());
                Bootstrap.LOG.error("Failed " + p.id + ", retaining prior bytecode", e);
            }
        }
        return input;
    }

    public synchronized List<Entry> snapshot() { return new ArrayList<>(entries.values()); }
}
