package dev.mrsegsrial.overdrive.watchdog;

import java.lang.management.*;
import java.util.*;

/** Only snapshots cross threads. No client or OpenGL references. */
final class RenderStats {
    private final long client, first;
    private final Long initialCpu;
    private long reduced, next, entities, particles;
    private int limit, entitySamples, particleSamples;

    RenderStats(long client, long reduced) {
        this.client=client;
        first=reduced;
        initialCpu=cpu();
    }

    private Long cpu() {
        try {
            ThreadMXBean bean=ManagementFactory.getThreadMXBean();
            if (bean.isThreadCpuTimeSupported() && bean.isThreadCpuTimeEnabled()) {
                long value=bean.getThreadCpuTime(client);
                if (value>=0) return value;
            }
        } catch (RuntimeException ignored) { }
        return null;
    }

    boolean due(long now) {
        if (next!=0 && now-next<0) return false;
        next=now+500000000L;
        return true;
    }

    void sample(int count, int effects) {
        if (count>=0) { entities+=count; entitySamples++; }
        if (effects>=0) { particles+=effects; particleSamples++; }
    }

    void budget(long total, int current) {
        reduced=total;
        limit=current;
    }

    Map<String,Object> snapshot() {
        Map<String,Object> out=new LinkedHashMap<>();
        Long ns=Memory.delta(cpu(),initialCpu);
        out.put("clientThreadCpuMs",ns==null ? null : ns/1e6);
        for (String key:new String[]{"gpuMs","tileRendererCalls","chunkRebuilds","culledObjects"}) out.put(key,null);
        out.put("entitySamples",entitySamples);
        out.put("meanRenderGlobalEntities",entitySamples==0 ? null : (double)entities/entitySamples);
        out.put("particleSamples",particleSamples);
        out.put("meanActiveParticles",particleSamples==0 ? null : (double)particles/particleSamples);
        out.put("waterMotesReduced",limit==0 || reduced<first ? null : reduced-first);
        out.put("lastMoteLimitPerTick",limit==0 ? null : limit);
        return out;
    }
}
