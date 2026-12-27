package dev.mrsegsrial.overdrive.watchdog;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class RenderStatsTest {
    @Test public void missingCountersAndIntervalDeltas() {
        RenderStats r=new RenderStats(Thread.currentThread().getId(),10);
        assertTrue(r.due(1));
        assertFalse(r.due(1000000));
        assertTrue(r.due(500000001));
        assertNull(r.snapshot().get("meanActiveParticles"));
        assertNull(r.snapshot().get("waterMotesReduced"));
        r.sample(-1,10);
        r.sample(4,20);
        r.budget(22,14);
        Map<String,Object> data=r.snapshot();
        assertEquals(4.0,data.get("meanRenderGlobalEntities"));
        assertEquals(15.0,data.get("meanActiveParticles"));
        assertEquals(12L,data.get("waterMotesReduced"));
        assertNull(data.get("gpuMs"));
    }
}
