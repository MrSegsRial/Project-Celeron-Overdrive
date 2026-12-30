package dev.mrsegsrial.overdrive.watchdog;

import com.sun.management.GarbageCollectionNotificationInfo;
import java.io.*;
import java.lang.management.*;
import java.util.*;
import javax.management.*;
import javax.management.openmbean.CompositeData;

/** One benchmark only. Never change JVM-wide allocation tracking settings. */
final class VmProbe implements NotificationListener {
    private final List<NotificationEmitter> sources = new ArrayList<>();
    private final Series pauses = new Series(256);
    private final long since = ManagementFactory.getRuntimeMXBean().getUptime();
    private final Long serverId, clientId, serverBytes, clientBytes;
    final HeapWatch heap;
    private boolean closed;

    VmProbe(Thread server, Thread client, boolean heapWatch) {
        heap=heapWatch ? new HeapWatch() : null;
        serverId = server == null ? null : server.getId();
        clientId = client == null ? null : client.getId();
        serverBytes = bytes(serverId);
        clientBytes = bytes(clientId);
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            // For concurrent collectors a notification can describe an entire cycle.
            if (!(gc instanceof NotificationEmitter) ||
                    !Arrays.asList("Copy","MarkSweepCompact","PS Scavenge","PS MarkSweep").contains(gc.getName())) continue;
            NotificationEmitter emitter = (NotificationEmitter) gc;
            try {
                emitter.addNotificationListener(this, null, null);
                sources.add(emitter);
            } catch (RuntimeException ignored) { /* unavailable */ }
        }
    }

    private static Long bytes(Long id) {
        if (id == null) return null;
        try {
            ThreadMXBean threads = ManagementFactory.getThreadMXBean();
            if (threads instanceof com.sun.management.ThreadMXBean) {
                com.sun.management.ThreadMXBean b = (com.sun.management.ThreadMXBean) threads;
                if (b.isThreadAllocatedMemorySupported() && b.isThreadAllocatedMemoryEnabled()) {
                    long value = b.getThreadAllocatedBytes(id);
                    if (value >= 0) return value;
                }
            }
        } catch (RuntimeException | LinkageError ignored) { }
        return null;
    }

    static Long residentBytes() {
        try (BufferedReader reader = new BufferedReader(new FileReader("/proc/self/status"))) {
            for (String line; (line = reader.readLine()) != null;)
                if (line.startsWith("VmRSS:")) return 1024L * Long.parseLong(line.trim().split("\\s+")[1]);
        } catch (IOException | RuntimeException ignored) { }
        return null;
    }

    @Override public synchronized void handleNotification(Notification event, Object ignored) {
        if (closed || !GarbageCollectionNotificationInfo.GARBAGE_COLLECTION_NOTIFICATION.equals(event.getType())) return;
        try {
            GarbageCollectionNotificationInfo gc = GarbageCollectionNotificationInfo.from((CompositeData)event.getUserData());
            com.sun.management.GcInfo info = gc.getGcInfo();
            if (info.getStartTime() >= since) {
                pauses.add(info.getDuration() * 1000000L);
                if (heap!=null) heap.pause(info.getDuration(),gc.getGcAction(),info.getMemoryUsageAfterGc());
            }
        } catch (RuntimeException | LinkageError unavailable) { /* unsupported JVM payload */ }
    }

    static Double rate(Long after, Long before, double seconds) {
        Long delta = Memory.delta(after, before);
        return delta == null || seconds <= 0 ? null : delta / seconds;
    }

    void finish(Map<String,Object> data, double seconds) {
        data.put("serverAllocatedBytesPerSecond", rate(bytes(serverId),serverBytes,seconds));
        data.put("clientAllocatedBytesPerSecond", rate(bytes(clientId),clientBytes,seconds));
        synchronized (this) {
            closed = true;
            data.put("heapWatch",heap==null ? null : heap.result());
            data.put("gcPauseNotificationsSupported", !sources.isEmpty());
            data.put("gcPauses", pauses.snapshot(false));
        }
        for (NotificationEmitter source : sources) {
            try { source.removeNotificationListener(this); }
            catch (ListenerNotFoundException | RuntimeException ignored) { }
        }
        data.put("processRssEndBytes", residentBytes());
    }
}
