# SURVIVAL measurements

See [method and limitations](../survival.md) before interpreting these results. A dash indicates unavailable data.

## Server

3 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 54.00 | 59.10 | 53.26 | -1.4% | -9.9% |
| Observed peak RSS MiB | 1097.46 | 1067.99 | 1101.70 | +0.4% | +3.2% |
| Peak sampled heap MiB | 764.59 | 752.68 | 754.35 | -1.3% | +0.2% |
| Peak sampled committed MiB | 991.00 | 972.50 | 969.00 | -2.2% | -0.4% |
| Peak before GC MiB | 776.72 | 785.16 | 791.67 | +1.9% | +0.8% |
| Last after GC MiB | 236.87 | 243.05 | 245.74 | +3.7% | +1.1% |
| Last after full GC MiB | 123.42 | 124.86 | 124.70 | +1.0% | -0.1% |
| GC events | 35.00 | 34.00 | 33.00 | -5.7% | -2.9% |
| GC events/s | 0.42 | 0.42 | 0.44 | +3.9% | +3.8% |
| GC p50 ms | 74.80 | 71.03 | 65.19 | -12.8% | -8.2% |
| GC p95 ms | 520.53 | 619.41 | 413.40 | -20.6% | -33.3% |
| GC p99 ms | 761.70 | 920.72 | 691.71 | -9.2% | -24.9% |
| GC maximum ms | 761.70 | 920.72 | 691.71 | -9.2% | -24.9% |
| GC total ms | 5208.98 | 5303.41 | 4485.42 | -13.9% | -15.4% |
| Cascading warnings | 25.00 | 25.00 | 23.00 | -8.0% | -8.0% |
| Startup chunk loads | 1139.00 | 1139.00 | 1138.00 | -0.1% | -0.1% |
| Chunk loads/s | 351.22 | 344.73 | 392.98 | +11.9% | +14.0% |
| 100 lanes mean MSPT | 35.83 | 36.37 | 28.61 | -20.1% | -21.3% |
| 100 lanes p95 MSPT | 264.92 | 252.08 | 196.71 | -25.7% | -22.0% |
| 100 lanes p99 MSPT | 391.80 | 392.30 | 339.10 | -13.5% | -13.6% |
| 100 lanes TPS | 26.20 | 25.65 | 32.08 | +22.4% | +25.1% |
| 100 lanes KiB/tick | 2341.00 | 2416.39 | 1712.65 | -26.8% | -29.1% |
| 100 lanes MiB/s | 57.77 | 60.52 | 55.20 | -4.4% | -8.8% |
| 500 lanes mean MSPT | 89.41 | 92.77 | 81.67 | -8.7% | -12.0% |
| 500 lanes p95 MSPT | 564.52 | 579.18 | 479.62 | -15.0% | -17.2% |
| 500 lanes p99 MSPT | 1261.72 | 1251.82 | 1154.12 | -8.5% | -7.8% |
| 500 lanes TPS | 10.67 | 10.30 | 11.62 | +8.9% | +12.9% |
| 500 lanes KiB/tick | 6217.31 | 6217.36 | 4325.59 | -30.4% | -30.4% |
| 500 lanes MiB/s | 64.79 | 62.52 | 49.10 | -24.2% | -21.5% |
| 1000 lanes mean MSPT | 167.78 | 170.31 | 156.73 | -6.6% | -8.0% |
| 1000 lanes p95 MSPT | 1262.96 | 1038.06 | 1080.84 | -14.4% | +4.1% |
| 1000 lanes p99 MSPT | 2256.15 | 2516.39 | 2102.78 | -6.8% | -16.4% |
| 1000 lanes TPS | 5.70 | 5.66 | 6.18 | +8.4% | +9.1% |
| 1000 lanes KiB/tick | 10446.14 | 10610.96 | 6540.85 | -37.4% | -38.4% |
| 1000 lanes MiB/s | 57.85 | 58.50 | 40.37 | -30.2% | -31.0% |

## Client

1 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 105.98 | 87.79 | 97.57 | -7.9% | +11.1% |
| Observed peak RSS MiB | 2088.88 | 2109.34 | 2054.41 | -1.6% | -2.6% |
| Peak sampled heap MiB | 726.96 | 998.85 | 997.85 | +37.3% | -0.1% |
| Peak sampled committed MiB | 1298.00 | 1252.00 | 1305.50 | +0.6% | +4.3% |
| Peak before GC MiB | 999.69 | 1047.23 | 997.90 | -0.2% | -4.7% |
| Last after GC MiB | 475.21 | 472.40 | 479.69 | +0.9% | +1.5% |
| Last after full GC MiB | 475.21 | 472.40 | 479.69 | +0.9% | +1.5% |
| GC events | 74.00 | 69.00 | 72.00 | -2.7% | +4.3% |
| GC events/s | 0.50 | 0.52 | 0.53 | +6.4% | +2.7% |
| GC p50 ms | 85.96 | 70.05 | 63.95 | -25.6% | -8.7% |
| GC p95 ms | 1397.61 | 928.34 | 1168.72 | -16.4% | +25.9% |
| GC p99 ms | 2280.83 | 2224.19 | 1953.36 | -14.4% | -12.2% |
| GC maximum ms | 2280.83 | 2224.19 | 1953.36 | -14.4% | -12.2% |
| GC total ms | 18091.42 | 16072.75 | 14741.81 | -18.5% | -8.3% |
| Cascading warnings | 25.00 | 23.00 | 23.00 | -8.0% | +0.0% |
| World ready s | 123.37 | 108.85 | 112.87 | -8.5% | +3.7% |
| FPS | 23.30 | 21.17 | 24.26 | +4.1% | +14.6% |
| Frame p50 ms | 40.41 | 42.27 | 37.98 | -6.0% | -10.1% |
| Frame p95 ms | 59.63 | 72.44 | 59.67 | +0.1% | -17.6% |
| Frame p99 ms | 118.16 | 162.71 | 123.86 | +4.8% | -23.9% |
| Frame maximum ms | 219.98 | 175.69 | 156.86 | -28.7% | -10.7% |
| Frames over 50 ms | 48.00 | 87.00 | 60.00 | +25.0% | -31.0% |
| Client thread MiB/s | 0.92 | 0.84 | 0.93 | +0.5% | +10.2% |

## Optifine

1 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 106.89 | 123.16 | 117.22 | +9.7% | -4.8% |
| Observed peak RSS MiB | 2103.10 | 2089.58 | 2082.19 | -1.0% | -0.4% |
| Peak sampled heap MiB | 997.39 | 816.14 | 846.40 | -15.1% | +3.7% |
| Peak sampled committed MiB | 1293.00 | 1254.00 | 1345.00 | +4.0% | +7.3% |
| Peak before GC MiB | 1007.08 | 983.17 | 965.88 | -4.1% | -1.8% |
| Last after GC MiB | 503.27 | 505.54 | 506.78 | +0.7% | +0.2% |
| Last after full GC MiB | 503.27 | 505.54 | 506.78 | +0.7% | +0.2% |
| GC events | 76.00 | 85.00 | 83.00 | +9.2% | -2.4% |
| GC events/s | 0.50 | 0.51 | 0.52 | +2.7% | +1.7% |
| GC p50 ms | 68.50 | 71.27 | 71.47 | +4.3% | +0.3% |
| GC p95 ms | 846.06 | 1386.02 | 870.36 | +2.9% | -37.2% |
| GC p99 ms | 2599.43 | 2465.06 | 2399.25 | -7.7% | -2.7% |
| GC maximum ms | 2599.43 | 2465.06 | 2399.25 | -7.7% | -2.7% |
| GC total ms | 16305.46 | 18148.79 | 18096.21 | +11.0% | -0.3% |
| Cascading warnings | 23.00 | 25.00 | 25.00 | +8.7% | +0.0% |
| World ready s | 130.06 | 145.84 | 137.59 | +5.8% | -5.7% |
| FPS | 23.83 | 24.60 | 22.54 | -5.4% | -8.4% |
| Frame p50 ms | 39.03 | 39.45 | 42.08 | +7.8% | +6.7% |
| Frame p95 ms | 60.37 | 56.09 | 61.99 | +2.7% | +10.5% |
| Frame p99 ms | 107.23 | 79.77 | 81.03 | -24.4% | +1.6% |
| Frame maximum ms | 150.93 | 83.07 | 96.07 | -36.3% | +15.7% |
| Frames over 50 ms | 45.00 | 45.00 | 89.00 | +97.8% | +97.8% |
| Client thread MiB/s | 1.72 | 1.58 | 1.50 | -12.4% | -5.0% |
