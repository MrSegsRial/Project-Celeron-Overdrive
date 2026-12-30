package dev.mrsegsrial.overdrive.watchdog;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class VmProbeTest {
    @Test public void threadRatesHandleMissingAndResetCounters() {
        assertNull(VmProbe.rate(null,10L,2));
        assertNull(VmProbe.rate(0L,10L,2));
        assertNull(VmProbe.rate(20L,10L,0));
        assertEquals(5,VmProbe.rate(20L,10L,2),0);
    }

    @Test public void missingClientIsNullAndListenerCloses() {
        VmProbe probe = new VmProbe(Thread.currentThread(),null,true);
        Map<String,Object> data = new HashMap<>();
        probe.finish(data,1);
        assertTrue(data.containsKey("clientAllocatedBytesPerSecond"));
        assertNull(data.get("clientAllocatedBytesPerSecond"));
        if (data.get("serverAllocatedBytesPerSecond")!=null)
            assertTrue((double)data.get("serverAllocatedBytesPerSecond")>=0);
        assertTrue(data.containsKey("gcPauses"));
    }
}
