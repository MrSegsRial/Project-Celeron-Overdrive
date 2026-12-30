# Preliminary server measurements

Single trials. Client data and repeats pending.

## Server

1 launches per case. Each column gives the median of per-launch results. Differences use unrounded medians. Positive means a larger value.

| Metric | A control | B PHANTOM | C SURVIVAL | C vs A | C vs B |
|---|---:|---:|---:|---:|---:|
| Startup s | 52.81 | 59.10 | 48.12 | -8.9% | -18.6% |
| Observed peak RSS MiB | 1097.46 | 1110.00 | 1107.38 | +0.9% | -0.2% |
| Peak sampled heap MiB | 804.87 | 793.36 | 754.35 | -6.3% | -4.9% |
| Peak sampled committed MiB | 987.50 | 972.50 | 969.00 | -1.9% | -0.4% |
| Peak before GC MiB | 804.87 | 793.84 | 791.67 | -1.6% | -0.3% |
| Last after GC MiB | 241.99 | 243.05 | 252.32 | +4.3% | +3.8% |
| Last after full GC MiB | 126.58 | 123.13 | 126.54 | -0.0% | +2.8% |
| GC events | 33.00 | 34.00 | 33.00 | +0.0% | -2.9% |
| GC events/s | 0.42 | 0.42 | 0.49 | +17.8% | +16.6% |
| GC p50 ms | 74.80 | 71.03 | 67.08 | -10.3% | -5.6% |
| GC p95 ms | 520.53 | 619.41 | 502.15 | -3.5% | -18.9% |
| GC p99 ms | 761.70 | 878.07 | 691.71 | -9.2% | -21.2% |
| GC maximum ms | 761.70 | 878.07 | 691.71 | -9.2% | -21.2% |
| GC total ms | 5208.98 | 5303.41 | 3894.04 | -25.2% | -26.6% |
| Cascading warnings | 25.00 | 23.00 | 23.00 | -8.0% | +0.0% |
| Startup chunk loads | 1139.00 | 1138.00 | 1138.00 | -0.1% | +0.0% |
| Chunk loads/s | 396.39 | 344.73 | 399.03 | +0.7% | +15.8% |
| 100 lanes mean MSPT | 35.83 | 28.51 | 26.87 | -25.0% | -5.8% |
| 100 lanes p95 MSPT | 276.57 | 215.01 | 182.57 | -34.0% | -15.1% |
| 100 lanes p99 MSPT | 355.55 | 327.20 | 339.10 | -4.6% | +3.6% |
| 100 lanes TPS | 26.20 | 32.15 | 33.69 | +28.6% | +4.8% |
| 100 lanes KiB/tick | 2341.00 | 2180.06 | 1677.70 | -28.3% | -23.0% |
| 100 lanes MiB/s | 59.91 | 68.46 | 55.20 | -7.9% | -19.4% |
| 500 lanes mean MSPT | 84.34 | 81.95 | 75.69 | -10.3% | -7.6% |
| 500 lanes p95 MSPT | 452.06 | 491.90 | 423.02 | -6.4% | -14.0% |
| 500 lanes p99 MSPT | 1261.23 | 1251.82 | 1154.12 | -8.5% | -7.8% |
| 500 lanes TPS | 11.32 | 11.66 | 12.56 | +10.9% | +7.7% |
| 500 lanes KiB/tick | 6217.27 | 6217.36 | 4302.67 | -30.8% | -30.8% |
| 500 lanes MiB/s | 68.72 | 70.78 | 52.77 | -23.2% | -25.4% |
| 1000 lanes mean MSPT | 167.78 | 153.38 | 126.53 | -24.6% | -17.5% |
| 1000 lanes p95 MSPT | 1262.96 | 1038.06 | 794.68 | -37.1% | -23.4% |
| 1000 lanes p99 MSPT | 2132.90 | 2228.45 | 1864.17 | -12.6% | -16.3% |
| 1000 lanes TPS | 5.70 | 6.26 | 7.57 | +32.9% | +20.8% |
| 1000 lanes KiB/tick | 10399.75 | 10610.96 | 6512.95 | -37.4% | -38.6% |
| 1000 lanes MiB/s | 57.85 | 64.90 | 48.14 | -16.8% | -25.8% |
