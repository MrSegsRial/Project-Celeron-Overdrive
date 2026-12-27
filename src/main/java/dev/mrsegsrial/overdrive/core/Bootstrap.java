package dev.mrsegsrial.overdrive.core;

import java.io.*;
import java.nio.file.*;
import java.util.Map;
import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.*;

@IFMLLoadingPlugin.Name("OverdriveCore")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(1101)
@IFMLLoadingPlugin.TransformerExclusions("dev.mrsegsrial.overdrive.core.")
public final class Bootstrap implements IFMLLoadingPlugin {
    public static final Logger LOG = LogManager.getLogger("celeronoverdrive");
    public static volatile PatchRegistry registry;
    public static Settings settings;
    public static Path reports;
    private static Path marker;

    public String[] getASMTransformerClass() { return new String[]{Transformer.class.getName()}; }
    public String getModContainerClass() { return null; }
    public String getSetupClass() { return null; }
    public String getAccessTransformerClass() { return null; }

    public void injectData(Map<String, Object> data) {
        Path home = ((File) data.get("mcLocation")).toPath();
        settings = Settings.read(home.resolve("config"));
        reports = home.resolve("celeronoverdrive");
        marker = reports.resolve("starting");
        try {
            Files.createDirectories(reports);
            if (Files.exists(marker)) LOG.warn("Previous startup did not reach load complete. Try SAFE and disable experimental patches.");
            Files.write(marker, settings.profile.name().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        } catch (IOException e) { LOG.warn("Cannot record startup", e); }
        PatchRegistry r = new PatchRegistry(settings);
        FacingPatch.register(r);
        EnumReads.register(r);
        r.register(new ParticlePatch());
        registry = r;
    }

    public static void complete() {
        try { Files.deleteIfExists(marker); }
        catch (IOException e) { LOG.warn("Cannot clear startup marker", e); }
    }

    public static final class Transformer implements IClassTransformer {
        public byte[] transform(String raw, String name, byte[] bytes) {
            PatchRegistry r = registry;
            return r == null ? bytes : r.transform(name, bytes);
        }
    }
}
