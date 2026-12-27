package dev.mrsegsrial.overdrive.watchdog;

import org.junit.Test;
import static org.junit.Assert.*;

public class SamplerTest {
    @Test public void updateFramesTakePriorityOverGenericCalls() {
        StackTraceElement jvm = new StackTraceElement("java.util.List", "get", null, -1);
        StackTraceElement helper = new StackTraceElement("example.Helper", "query", null, -1);
        assertNull(Sampler.operation(new StackTraceElement[]{jvm}));
        assertEquals("example.Helper.query", Sampler.operation(new StackTraceElement[]{jvm, helper}));
        for (String method : new String[]{"func_70071_h_", "func_73660_a"}) {
            StackTraceElement owner = new StackTraceElement("example.Owner", method, null, -1);
            assertEquals("example.Owner." + method, Sampler.operation(new StackTraceElement[]{jvm, helper, owner}));
        }
    }
}
