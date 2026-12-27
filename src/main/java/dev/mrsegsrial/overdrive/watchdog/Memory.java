package dev.mrsegsrial.overdrive.watchdog;

import java.lang.management.*;
import java.util.List;

final class Memory {
    private static final List<GarbageCollectorMXBean> BEANS = ManagementFactory.getGarbageCollectorMXBeans();
    final long usedBytes, committedBytes, maxBytes;
    final Long gcCount, gcMillis;

    Memory() {
        Runtime vm = Runtime.getRuntime();
        committedBytes = vm.totalMemory();
        usedBytes = committedBytes - vm.freeMemory();
        maxBytes = vm.maxMemory();
        long count = 0, millis = 0;
        boolean counts = !BEANS.isEmpty(), times = counts;
        for (GarbageCollectorMXBean bean : BEANS) {
            long n = bean.getCollectionCount(), ms = bean.getCollectionTime();
            counts &= n >= 0;
            times &= ms >= 0;
            count += n;
            millis += ms;
        }
        gcCount = counts ? count : null;
        gcMillis = times ? millis : null;
    }

    static Long delta(Long after, Long before) {
        return after == null || before == null || after < before ? null : after - before;
    }
}
