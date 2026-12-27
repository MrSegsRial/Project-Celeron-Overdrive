package dev.mrsegsrial.overdrive.watchdog;

import java.util.*;
import dev.mrsegsrial.overdrive.core.Bootstrap;

/** Sample only the thread stack. No game objects may be accessed from this worker. */
final class Sampler extends Thread {
    private final Thread target;
    private final long deadline;
    private final Map<String,Integer> counts = new HashMap<>();
    private int other;
    volatile long activeTick;

    Sampler(Thread target, long deadline) {
        super("WATCHDOG sampler");
        this.target = target;
        this.deadline = deadline;
        setDaemon(true);
    }

    public void run() {
        try {
            while (!isInterrupted() && target.isAlive() && deadline - System.nanoTime() > 0) {
                Thread.sleep(50 + java.util.concurrent.ThreadLocalRandom.current().nextInt(31));
                long tick = activeTick;
                if (tick == 0 || deadline - System.nanoTime() <= 0) continue;
                StackTraceElement[] trace = target.getStackTrace();
                if (tick != activeTick || isInterrupted()) continue;
                String operation = operation(trace);
                if (operation != null) record(operation);
            }
        } catch (InterruptedException stop) {
            interrupt();
        } catch (SecurityException e) { Bootstrap.LOG.warn("Stack samples unavailable", e); }
    }

    // Prefer update frames to shared helpers. The declaring class is the only
    // attribution available without instrumenting the receiver.
    static String operation(StackTraceElement[] trace) {
        StackTraceElement leaf = null;
        for (StackTraceElement frame : trace) {
            String name = frame.getClassName();
            if (name.startsWith("java.") || name.startsWith("sun.") || name.startsWith("jdk.")
                    || name.startsWith("dev.mrsegsrial.overdrive.")) continue;
            if (leaf == null) leaf = frame;
            if ("func_70071_h_".equals(frame.getMethodName()) || "func_73660_a".equals(frame.getMethodName()))
                return name + "." + frame.getMethodName();
        }
        return leaf == null ? null : leaf.getClassName() + "." + leaf.getMethodName();
    }

    private synchronized void record(String key) {
        if (counts.size() < 128 || counts.containsKey(key)) counts.merge(key, 1, Integer::sum);
        else other++;
    }

    synchronized Map<String,Integer> snapshot() {
        Map<String,Integer> result = new LinkedHashMap<>();
        counts.entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .forEach(e -> result.put(e.getKey(), e.getValue()));
        if (other > 0) result.put("[other]", other);
        return result;
    }
}
