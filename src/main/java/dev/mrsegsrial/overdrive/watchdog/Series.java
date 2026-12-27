package dev.mrsegsrial.overdrive.watchdog;

import java.util.Arrays;

/** Nanosecond durations. Sorting is confined to snapshots. */
final class Series {
    private final long[] ring;
    private long count, total, recent;
    Series(int capacity) { ring = new long[capacity]; }

    void add(long ns) {
        int i = (int) (count % ring.length);
        if (count >= ring.length) recent -= ring[i];
        ring[i] = ns;
        recent += ns;
        total += ns;
        count++;
    }

    void clear() { count = total = recent = 0; }

    private int size() { return (int) Math.min(count, ring.length); }

    Double recentRate() { return recent == 0 ? null : 1e9 * size() / recent; }
    Double rate() { return total == 0 ? null : 1e9 * count / total; }

    Stats snapshot(boolean rolling) {
        if (count == 0) return null;
        long[] values = Arrays.copyOf(ring, size());
        Arrays.sort(values);
        return new Stats(rolling ? size() : count, rolling ? recent : total, values);
    }

    static final class Stats {
        public final long observations;
        public final int percentileWindow;
        public final double meanMs, p50Ms, p95Ms, p99Ms;

        Stats(long count, long sum, long[] sorted) {
            observations = count;
            percentileWindow = sorted.length;
            meanMs = sum / (1e6 * count);
            p50Ms = percentile(sorted, 50);
            p95Ms = percentile(sorted, 95);
            p99Ms = percentile(sorted, 99);
        }

        private static double percentile(long[] sorted, int percent) {
            return sorted[(sorted.length * percent - 1) / 100] / 1e6;
        }
    }
}
