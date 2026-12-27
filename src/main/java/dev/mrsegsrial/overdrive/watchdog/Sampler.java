package dev.mrsegsrial.overdrive.watchdog;

import java.util.*;
import dev.mrsegsrial.overdrive.core.Bootstrap;

/** Sample only the thread stack. No game objects may be accessed from this worker. */
final class Sampler extends Thread {
    private final Thread target;
    private final long deadline;
    private final Map<String,Integer> counts = new HashMap<>();
    private int other;
    private final Map<String,String> owners;
    private final Map<String,Integer> entity = new HashMap<>(), tile = new HashMap<>(), mod = new HashMap<>();
    private long captureNanos;
    private int captures;
    volatile long activeTick;

    Sampler(Thread target, long deadline, boolean extended) {
        super("WATCHDOG sampler");
        this.target = target;
        this.deadline = deadline;
        owners = extended ? new HashMap<>() : null;
        if (extended) {
            for (net.minecraftforge.fml.common.ModContainer c :
                    net.minecraftforge.fml.common.Loader.instance().getActiveModList()) {
                List<String> packages = c.getOwnedPackages();
                if (packages != null) for (String pkg : packages)
                    owners.merge(pkg,c.getModId(),(a,b) -> a.equals(b) ? a : "ambiguous");
            }
        }
        setDaemon(true);
    }

    public void run() {
        try {
            while (!isInterrupted() && target.isAlive() && deadline - System.nanoTime() > 0) {
                Thread.sleep(50 + java.util.concurrent.ThreadLocalRandom.current().nextInt(31));
                long tick = activeTick;
                if (tick == 0 || deadline - System.nanoTime() <= 0) continue;
                long start = System.nanoTime();
                StackTraceElement[] trace = target.getStackTrace();
                long duration = System.nanoTime()-start;
                synchronized (this) {
                    captures++;
                    captureNanos += duration;
                }
                if (tick != activeTick || isInterrupted()) continue;
                String operation = operation(trace);
                if (operation != null) record(operation, trace);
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

    private static void hit(Map<String,Integer> hits, String key) {
        if (!hits.containsKey(key) && hits.size() >= 128) key = "[other]";
        hits.merge(key,1,Integer::sum);
    }

    private synchronized void record(String key, StackTraceElement[] trace) {
        if (owners != null) {
            // Attribute one innermost update frame per hit, never load a sampled class.
            for (StackTraceElement frame : trace) {
                String method = frame.getMethodName(), name = frame.getClassName();
                if ("func_70071_h_".equals(method)) hit(entity,name);
                else if ("func_73660_a".equals(method)) hit(tile,name);
                else continue;
                int dot = name.lastIndexOf('.');
                String owner = dot < 0 ? null : owners.get(name.substring(0,dot));
                hit(mod, owner == null ? "unattributed" : owner);
                break;
            }
        }
        if (counts.size() < 128 || counts.containsKey(key)) counts.merge(key, 1, Integer::sum);
        else other++;
    }

    synchronized Map<String,Object> details() {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("captureAttempts", captures);
        result.put("stackCaptureWallMs", captureNanos / 1e6);
        if (owners != null) {
            result.put("entityUpdateFrameHits", new TreeMap<>(entity));
            result.put("tickableUpdateFrameHits", new TreeMap<>(tile));
            result.put("updatePackageOwnerHits", new TreeMap<>(mod));
        }
        return result;
    }

    synchronized Map<String,Integer> snapshot() {
        Map<String,Integer> result = new LinkedHashMap<>();
        counts.entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue().reversed())
                .forEach(e -> result.put(e.getKey(), e.getValue()));
        if (other > 0) result.put("[other]", other);
        return result;
    }
}
