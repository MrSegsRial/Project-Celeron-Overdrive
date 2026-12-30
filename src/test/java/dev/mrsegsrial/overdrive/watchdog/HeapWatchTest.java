package dev.mrsegsrial.overdrive.watchdog;

import java.util.*;
import java.lang.management.MemoryUsage;
import org.junit.Test;
import static org.junit.Assert.*;

public class HeapWatchTest {
    @Test public void noMissingPoolIsReportedAsZero() {
        Map<String,MemoryUsage> usage=new HashMap<>();
        usage.put("young",new MemoryUsage(0,5,10,12));
        usage.put("native",new MemoryUsage(0,8,10,12));
        List<String> heap=Arrays.asList("young","old");
        assertNull(HeapWatch.heapBytes(heap,usage));
        usage.put("old",new MemoryUsage(0,7,10,12));
        assertEquals(Long.valueOf(12),HeapWatch.heapBytes(heap,usage));
    }
    @Test public void timeGateAndGcAggregation() {
        HeapWatch h=new HeapWatch();
        h.sample(1);
        h.sample(999999999);
        h.sample(1000000001);
        assertEquals(2L,h.result().get("samples"));
        assertNull(h.result().get("maxPauseMs"));
        for (int i=0;i<300;i++) h.pause(i,"minor",Collections.emptyMap());
        assertEquals(299L,h.result().get("maxPauseMs"));
        assertEquals(44850L,h.result().get("totalPauseMs"));
        assertNull(h.result().get("lastAfterGcBytes"));
    }
}
