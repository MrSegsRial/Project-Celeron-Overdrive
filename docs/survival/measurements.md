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

2 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 101.30 | 93.30 | 96.37 | -4.9% | +3.3% |
| Observed peak RSS MiB | 2078.10 | 2079.54 | 2036.49 | -2.0% | -2.1% |
| Peak sampled heap MiB | 856.24 | 992.32 | 966.78 | +12.9% | -2.6% |
| Peak sampled committed MiB | 1329.00 | 1229.75 | 1297.75 | -2.4% | +5.5% |
| Peak before GC MiB | 992.61 | 1031.58 | 976.64 | -1.6% | -5.3% |
| Last after GC MiB | 475.77 | 475.98 | 477.88 | +0.4% | +0.4% |
| Last after full GC MiB | 475.77 | 475.98 | 477.88 | +0.4% | +0.4% |
| GC events | 73.50 | 68.50 | 74.00 | +0.7% | +8.0% |
| GC events/s | 0.52 | 0.51 | 0.54 | +3.7% | +6.5% |
| GC p50 ms | 83.53 | 68.46 | 68.68 | -17.8% | +0.3% |
| GC p95 ms | 1419.84 | 1261.93 | 1259.13 | -11.3% | -0.2% |
| GC p99 ms | 2279.31 | 2265.62 | 2156.79 | -5.4% | -4.8% |
| GC maximum ms | 2279.31 | 2265.62 | 2156.79 | -5.4% | -4.8% |
| GC total ms | 17224.46 | 16315.47 | 15405.41 | -10.6% | -5.6% |
| Cascading warnings | 25.00 | 24.00 | 23.00 | -8.0% | -4.2% |
| World ready s | 117.79 | 111.88 | 114.14 | -3.1% | +2.0% |
| FPS | 24.46 | 23.30 | 24.12 | -1.4% | +3.5% |
| Frame p50 ms | 38.66 | 40.09 | 38.78 | +0.3% | -3.3% |
| Frame p95 ms | 57.08 | 62.46 | 58.64 | +2.7% | -6.1% |
| Frame p99 ms | 94.04 | 118.24 | 102.10 | +8.6% | -13.6% |
| Frame maximum ms | 199.23 | 165.02 | 155.31 | -22.0% | -5.9% |
| Frames over 50 ms | 43.00 | 55.50 | 55.50 | +29.1% | +0.0% |
| Client thread MiB/s | 0.95 | 0.91 | 0.93 | -1.8% | +2.8% |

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
