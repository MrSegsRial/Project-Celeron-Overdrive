package dev.mrsegsrial.overdrive.core;

import java.net.URL;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class OverlapTest {
    @Test public void onlySkipKnownOptiFineTargetsWithDelta() {
        Set<String> present=new HashSet<>();
        ClassLoader loader=new ClassLoader(null) {
            @Override public URL getResource(String name) {
                return present.contains(name) ? OverlapTest.class.getResource("OverlapTest.class") : null;
            }
        };
        String model="net.minecraft.client.renderer.BlockModelRenderer";
        String particles="net.minecraft.client.particle.ParticleManager";
        present.add("optifine/OptiFineClassTransformer.class");
        assertFalse(PatchRegistry.optiFineOverlap(model,loader));
        present.add("patch/bvo.class.xdelta");
        assertTrue(PatchRegistry.optiFineOverlap(model,loader));
        assertFalse(PatchRegistry.optiFineOverlap(particles,loader));
        present.add("patch/btg.class.xdelta");
        assertTrue(PatchRegistry.optiFineOverlap(particles,loader));
        assertFalse(PatchRegistry.optiFineOverlap("net.minecraft.world.World",loader));
    }
}
