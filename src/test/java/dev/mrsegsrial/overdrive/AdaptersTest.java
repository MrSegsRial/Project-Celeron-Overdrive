package dev.mrsegsrial.overdrive;

import dev.mrsegsrial.overdrive.core.*;
import org.junit.Test;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

public class AdaptersTest {
    @Test public void onlyExactEnabledVersionInstantiates() {
        Adapters adapters = new Adapters();
        AtomicInteger loaded = new AtomicInteger();
        adapters.support("target", "1.0", () -> {
            loaded.incrementAndGet();
            return (id, version, registry) -> assertEquals("1.0", version);
        });
        Map<String,String> mods = new HashMap<>();
        PatchRegistry patches = new PatchRegistry(new Settings(new Properties()));
        adapters.activate(true, mods, patches);
        mods.put("target","1.1");
        adapters.activate(true, mods, patches);
        mods.put("target","1.0");
        adapters.activate(false, mods, patches);
        assertEquals(0, loaded.get());
        adapters.activate(true, mods, patches);
        assertEquals(1, loaded.get());
        assertTrue(patches.snapshot().isEmpty());
    }

    @Test public void samplingIsOptInAndBounded() {
        Properties props = new Properties();
        props.setProperty("benchmarkSeconds","0");
        props.setProperty("sampleSeconds","9999");
        Settings s = new Settings(props);
        assertFalse(s.sampleStacks);
        assertEquals(60, s.benchmarkSeconds);
        assertEquals(15, s.sampleSeconds);
        assertEquals(Settings.Profile.SAFE, s.profile);
    }
}
