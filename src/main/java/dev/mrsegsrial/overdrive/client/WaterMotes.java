package dev.mrsegsrial.overdrive.client;

import net.minecraft.client.particle.ParticleSuspend;
import java.util.Queue;

public final class WaterMotes {
    static MoteBudget budget;
    static Thread owner;

    public static boolean enqueue(Queue<Object> queue, Object particle) {
        if (budget!=null && Thread.currentThread()==owner && particle.getClass()==ParticleSuspend.class
                && !budget.admit()) return false;
        return queue.add(particle);
    }
}
