package dev.mrsegsrial.overdrive.watchdog;

import org.junit.Test;
import static org.junit.Assert.*;

public class SeriesTest {
    @Test public void recentWindowAndFullRunHaveDifferentMeans() {
        Series s = new Series(3);
        assertNull(s.snapshot(false));
        assertNull(s.rate());
        for (long value : new long[]{100,1,3,2}) s.add(value * 1000000);
        Series.Stats all = s.snapshot(false);
        assertEquals(4, all.observations);
        assertEquals(3, all.percentileWindow);
        assertEquals(26.5, all.meanMs, 0);
        assertEquals(2, all.p50Ms, 0);
        assertEquals(3, all.p95Ms, 0);
        assertEquals(2, s.snapshot(true).meanMs, 0);
        assertEquals(500, s.recentRate(), 0);
        s.clear();
        s.add(50000000);
        assertEquals(20, s.rate(), 0);
        assertEquals(50, s.snapshot(true).p99Ms, 0);
    }

    @Test public void percentilesAreNearestRank() {
        Series s = new Series(100);
        for (int i = 100; i > 0; i--) s.add(i * 1000000L);
        Series.Stats stats = s.snapshot(false);
        assertEquals(95, stats.p95Ms, 0);
        assertEquals(99, stats.p99Ms, 0);
        assertEquals(50, stats.p50Ms, 0);
    }

    @Test public void unsupportedOrResetGcIsUnavailable() {
        assertNull(Memory.delta(null, 1L));
        assertNull(Memory.delta(2L, 3L));
        assertEquals(Long.valueOf(9), Memory.delta(10L, 1L));
    }
}
