package dev.mrsegsrial.overdrive;

import java.util.*;
import net.minecraftforge.fml.common.*;
import dev.mrsegsrial.overdrive.core.Bootstrap;

public final class Compatibility {
    public final Map<String,String> mods = new TreeMap<>();
    public final Set<String> detected = new TreeSet<>();
    public final Map<String,String> integrations = new TreeMap<>();

    Compatibility() {
        for (ModContainer mod : Loader.instance().getActiveModList()) mods.put(mod.getModId(), mod.getVersion());
        detect("OptiFine", "optifine.OptiFineClassTransformer", "optifine");
        detect("FoamFix", "pl.asie.foamfix.coremod.FoamFixCore", "foamfix", "foamfixcore");
        detect("VanillaFix", null, "vanillafix");
        detect("BetterFPS", "guichaguri.betterfps.BetterFps", "betterfps");
        detect("Phosphor", null, "phosphor", "phosphor-lighting");
        detect("VintageFix", null, "vintagefix");
        detect("CensoredASM / LoliASM", "zone.rong.loliasm.core.LoliLoadingPlugin", "loliasm", "censoredasm");
        detect("AI Improvements", null, "aiimprovements");
        detect("Universal Tweaks", null, "universaltweaks");
        detect("Nothirium", null, "nothirium");
        detect("RenderLib", "meldexun.renderlib.asm.RenderLibPlugin", "renderlib");
        detect("Entity Culling", "dev.tr7zw.entityculling.EntityCullingEarlyLoader", "entityculling");
        detect("ConfigAnytime", "com.cleanroommc.configanytime.ConfigAnytimePlugin", "configanytime");
        detect("MixinBootstrap", "io.github.lxgaming.mixin.launch.MixinBootstrap");
        detect("spark", null, "spark");
        detect("MixinBooter", "zone.rong.mixinbooter.MixinBooterPlugin", "mixinbooter");
        Bootstrap.LOG.info("Detected performance projects {}", detected);
    }

    private void detect(String project, String marker, String... ids) {
        for (String id : ids) if (mods.containsKey(id)) { detected.add(project); return; }
        if (marker != null && getClass().getClassLoader().getResource(marker.replace('.', '/') + ".class") != null)
            detected.add(project);
    }
}
