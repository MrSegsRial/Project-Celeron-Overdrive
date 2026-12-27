package dev.mrsegsrial.overdrive.client;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class MoteBudgetTest {
    @Test public void limitResetsAndOtherEffectsAlwaysPass() {
        MoteBudget b = new MoteBudget(1);
        assertTrue(b.admit());
        assertFalse(b.admit());
        assertEquals(1,b.reduced);
        Queue<Object> q = new ArrayDeque<>();
        WaterMotes.budget=b;
        WaterMotes.owner=Thread.currentThread();
        try {
            Object effect = new Object();
            assertTrue(WaterMotes.enqueue(q,effect));
            assertSame(effect,q.remove());
        } finally { WaterMotes.budget=null; WaterMotes.owner=null; }
        b.tick();
        assertTrue(b.admit());
    }
    @Test public void gradualRecoveryAndDeadBand() {
        MoteBudget b = new MoteBudget(16);
        long time = 1;
        b.frame(time);
        for(int i=0;i<10;i++) b.frame(time+=100000000);
        assertEquals(16,b.limit);
        for(int i=0;i<10;i++) b.frame(time+=100000000);
        assertEquals(14,b.limit);
        for(int i=0;i<50;i++) b.frame(time+=40000000);
        assertEquals(14,b.limit);
        for(int i=0;i<200;i++) b.frame(time+=20000000);
        assertEquals(16,b.limit);
    }
}
