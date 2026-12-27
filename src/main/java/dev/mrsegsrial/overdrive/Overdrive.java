package dev.mrsegsrial.overdrive;

import dev.mrsegsrial.overdrive.core.Bootstrap;
import dev.mrsegsrial.overdrive.core.PatchRegistry;
import dev.mrsegsrial.overdrive.watchdog.Watchdog;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;

@Mod(modid = "celeronoverdrive", name = "Celeron Overdrive", version = "0.0.3", dependencies = "before:mekanism",
     acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*")
public final class Overdrive {
    public interface SideSetup { void install(Watchdog watchdog); }
    public static class ServerSetup implements SideSetup {
        public void install(Watchdog watchdog) { }
    }

    @SidedProxy(clientSide = "dev.mrsegsrial.overdrive.client.Diagnostics",
                serverSide = "dev.mrsegsrial.overdrive.Overdrive$ServerSetup")
    public static SideSetup side;
    private Watchdog watchdog;

    // The Mekanism enum loads during construction, before FML pre-init.
    private final java.util.Map<String,String> integrations = Adapters.install();

    @Mod.EventHandler public void setup(FMLPreInitializationEvent event) {
        Compatibility compatibility = new Compatibility();
        compatibility.integrations.putAll(integrations);
        watchdog = new Watchdog(compatibility);
        MinecraftForge.EVENT_BUS.register(watchdog);
        side.install(watchdog);
    }

    @Mod.EventHandler public void ready(FMLLoadCompleteEvent event) {
        for (PatchRegistry.Entry e : Bootstrap.registry.snapshot())
            Bootstrap.LOG.info("{} {} ({})", e.id, e.state, e.reason);
        Bootstrap.complete();
    }

    @Mod.EventHandler public void start(FMLServerStartingEvent event) {
        event.registerServerCommand(new BenchmarkCommand(watchdog));
    }

    @Mod.EventHandler public void stop(FMLServerStoppedEvent event) { watchdog.disconnect(); }
}
