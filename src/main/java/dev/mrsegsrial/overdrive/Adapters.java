package dev.mrsegsrial.overdrive;

import dev.mrsegsrial.overdrive.core.*;
import java.util.*;
import java.util.function.Supplier;

public final class Adapters {
    public interface Adapter {
        void register(String modId, String version, PatchRegistry patches);
    }

    private final Map<String, Map<String,Supplier<Adapter>>> factories = new LinkedHashMap<>();

    public void define(String modId) {
        factories.computeIfAbsent(modId, k -> new HashMap<>());
    }

    public void support(String modId, String exactVersion, Supplier<Adapter> factory) {
        define(modId);
        if (factories.get(modId).putIfAbsent(exactVersion, factory) != null)
            throw new IllegalArgumentException("Duplicate adapter " + modId + " " + exactVersion);
    }

    public Map<String,String> activate(boolean enabled, Map<String,String> mods, PatchRegistry registry) {
        Map<String,String> result = new LinkedHashMap<>();
        factories.forEach((id, byVersion) -> {
            String version = mods.get(id);
            if (!enabled) result.put(id, "disabled");
            else if (version == null) result.put(id, "absent");
            else if (!byVersion.containsKey(version)) result.put(id, "inactive, no verified adapter for " + version);
            else {
                try {
                    byVersion.get(version).get().register(id, version, registry);
                    result.put(id, "registered, see individual patch states");
                } catch (RuntimeException | LinkageError e) {
                    Bootstrap.LOG.error("Cannot register adapter for " + id, e);
                    result.put(id, "failed");
                }
            }
        });
        return result;
    }

    static void install(Compatibility environment) {
        Adapters registry = new Adapters();
        for (String id : Arrays.asList("gregtech", "mekanism", "appliedenergistics2",
                "immersiveengineering", "nuclearcraft", "thermalexpansion", "enderio",
                "industrialforegoing", "advancedrocketry", "hbm", "opencomputers")) registry.define(id);
        environment.integrations.putAll(registry.activate(Bootstrap.settings.adapters,
                environment.mods, Bootstrap.registry));
    }
}
