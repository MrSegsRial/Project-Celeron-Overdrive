package dev.mrsegsrial.overdrive.watchdog;

import java.lang.management.*;
import java.util.*;

/** A single optional recording. All callers serialize through Watchdog or VmProbe. */
final class HeapWatch {
    private final List<String> pools=new ArrayList<>();
    private long next, peak, committed, maxPause, totalPause, notifications, samples;
    private Long after, afterMajor;

    HeapWatch() {
        for (MemoryPoolMXBean p:ManagementFactory.getMemoryPoolMXBeans())
            if (p.getType()==MemoryType.HEAP) pools.add(p.getName());
    }

    void sample(long now) {
        if (samples>0 && now-next<0) return;
        next=now+1_000_000_000L;
        Runtime vm=Runtime.getRuntime();
        long bytes=vm.totalMemory();
        peak=Math.max(peak,bytes-vm.freeMemory());
        committed=Math.max(committed,bytes);
        samples++;
    }

    void pause(long millis, String action, Map<String,MemoryUsage> usage) {
        notifications++;
        maxPause=Math.max(maxPause,millis);
        totalPause+=millis;
        Long used=heapBytes(pools,usage);
        after=used;
        if ("end of major GC".equals(action)) afterMajor=used;
    }

    static Long heapBytes(List<String> pools, Map<String,MemoryUsage> usage) {
        if (pools.isEmpty()) return null;
        long sum=0;
        for (String pool:pools) {
            MemoryUsage entry=usage.get(pool);
            if (entry==null) return null;
            sum+=entry.getUsed();
        }
        return sum;
    }

    Map<String,Object> result() {
        Map<String,Object> data=new LinkedHashMap<>();
        data.put("samples",samples);
        data.put("peakSampledUsedBytes",samples==0 ? null : peak);
        data.put("peakSampledCommittedBytes",samples==0 ? null : committed);
        data.put("heapLimitBytes",Runtime.getRuntime().maxMemory());
        data.put("lastAfterGcBytes",after);
        data.put("lastAfterMajorGcBytes",afterMajor);
        data.put("pauseNotifications",notifications);
        data.put("maxPauseMs",notifications==0 ? null : maxPause);
        data.put("totalPauseMs",notifications==0 ? null : totalPause);
        return data;
    }
}
