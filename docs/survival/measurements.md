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

3 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 105.98 | 98.81 | 97.57 | -7.9% | -1.3% |
| Observed peak RSS MiB | 2088.88 | 2049.73 | 2054.41 | -1.6% | +0.2% |
| Peak sampled heap MiB | 985.53 | 985.78 | 976.40 | -0.9% | -1.0% |
| Peak sampled committed MiB | 1298.00 | 1252.00 | 1290.00 | -0.6% | +3.0% |
| Peak before GC MiB | 998.71 | 1015.94 | 997.90 | -0.1% | -1.8% |
| Last after GC MiB | 475.21 | 479.56 | 479.30 | +0.9% | -0.1% |
| Last after full GC MiB | 475.21 | 479.56 | 479.30 | +0.9% | -0.1% |
| GC events | 74.00 | 69.00 | 73.00 | -1.4% | +5.8% |
| GC events/s | 0.50 | 0.50 | 0.53 | +6.4% | +6.3% |
| GC p50 ms | 85.96 | 70.05 | 68.80 | -20.0% | -1.8% |
| GC p95 ms | 1442.06 | 1378.33 | 1179.29 | -18.2% | -14.4% |
| GC p99 ms | 2280.83 | 2267.63 | 2079.56 | -8.8% | -8.3% |
| GC maximum ms | 2280.83 | 2267.63 | 2079.56 | -8.8% | -8.3% |
| GC total ms | 18091.42 | 16558.19 | 16069.01 | -11.2% | -3.0% |
| Cascading warnings | 25.00 | 23.00 | 23.00 | -8.0% | +0.0% |
| World ready s | 123.37 | 114.92 | 115.41 | -6.5% | +0.4% |
| FPS | 25.24 | 23.23 | 23.97 | -5.0% | +3.2% |
| Frame p50 ms | 37.78 | 41.33 | 39.58 | +4.8% | -4.2% |
| Frame p95 ms | 55.62 | 59.84 | 59.67 | +7.3% | -0.3% |
| Frame p99 ms | 79.37 | 76.43 | 123.86 | +56.1% | +62.1% |
| Frame maximum ms | 178.48 | 154.35 | 156.86 | -12.1% | +1.6% |
| Frames over 50 ms | 38.00 | 57.00 | 60.00 | +57.9% | +5.3% |
| Client thread MiB/s | 0.98 | 0.95 | 0.94 | -3.8% | -1.1% |

## Optifine

2 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 111.45 | 116.91 | 116.46 | +4.5% | -0.4% |
| Observed peak RSS MiB | 2113.57 | 2084.91 | 2083.23 | -1.4% | -0.1% |
| Peak sampled heap MiB | 1015.54 | 839.80 | 938.90 | -7.5% | +11.8% |
| Peak sampled committed MiB | 1298.50 | 1285.25 | 1308.75 | +0.8% | +1.8% |
| Peak before GC MiB | 1035.35 | 982.65 | 1002.57 | -3.2% | +2.0% |
| Last after GC MiB | 506.26 | 503.17 | 508.92 | +0.5% | +1.1% |
| Last after full GC MiB | 506.26 | 503.17 | 508.92 | +0.5% | +1.1% |
| GC events | 74.50 | 84.50 | 80.00 | +7.4% | -5.3% |
| GC events/s | 0.49 | 0.52 | 0.51 | +5.3% | -0.7% |
| GC p50 ms | 75.58 | 70.82 | 73.28 | -3.0% | +3.5% |
| GC p95 ms | 966.83 | 1247.88 | 994.12 | +2.8% | -20.3% |
| GC p99 ms | 2363.96 | 2379.99 | 2262.39 | -4.3% | -4.9% |
| GC maximum ms | 2363.96 | 2379.99 | 2262.39 | -4.3% | -4.9% |
| GC total ms | 15991.22 | 17710.62 | 17104.28 | +7.0% | -3.4% |
| Cascading warnings | 23.00 | 24.00 | 25.00 | +8.7% | +4.2% |
| World ready s | 131.09 | 138.71 | 134.62 | +2.7% | -2.9% |
| FPS | 22.69 | 20.30 | 24.34 | +7.3% | +19.9% |
| Frame p50 ms | 41.72 | 47.25 | 39.02 | -6.5% | -17.4% |
| Frame p95 ms | 60.96 | 86.12 | 56.88 | -6.7% | -34.0% |
| Frame p99 ms | 108.75 | 116.47 | 78.34 | -28.0% | -32.7% |
| Frame maximum ms | 212.32 | 138.60 | 111.22 | -47.6% | -19.8% |
| Frames over 50 ms | 70.00 | 131.00 | 57.50 | -17.9% | -56.1% |
| Client thread MiB/s | 1.59 | 1.37 | 1.56 | -2.2% | +13.5% |
