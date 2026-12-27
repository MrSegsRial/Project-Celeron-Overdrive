package dev.mrsegsrial.overdrive.client;

/** Only counts new underwater specks. All state belongs to the client thread. */
final class MoteBudget {
    private final int maximum;
    private int admitted, frames, pressure;
    private long start;
    int limit;
    long reduced;
    MoteBudget(int maximum) { limit = this.maximum = maximum; }

    void tick() { admitted = 0; }
    boolean admit() {
        if (admitted < limit) { admitted++; return true; }
        reduced++;
        return false;
    }

    // Two consecutive one-second windows outside the dead band before changing one step.
    void frame(long now) {
        if (start==0 || now-start>3_000_000_000L) {
            start=now;
            frames=pressure=0;
            return;
        }
        frames++;
        if (now-start<1_000_000_000L) return;
        long mean = (now-start)/frames;
        int direction = mean>50_000_000 ? -1 : mean<33_000_000 ? 1 : 0;
        pressure = direction*pressure>0 ? pressure+direction : direction;
        if (Math.abs(pressure)>=2) {
            limit=Math.max(1,Math.min(maximum,limit+direction*Math.max(1,maximum/8)));
            pressure=0;
        }
        start=now;
        frames=0;
    }
}
