# Roadmap

First repeat the [SURVIVAL physical acceptance checklist](survival.md#physical-acceptance-checklist). Resolve the standard-client tail regression and check G6 pre1 texture compatibility before considering stable promotion.

1. Repeat the baseline on an N4020 with UHD 600 and 4 GB RAM, using 1.5 GB and 2 GB heaps when the OS can accommodate them. Record swap pressure, frame tails, GC and tick tails. Test both a minimal instance and a pinned industrial pack.
2. Exercise mixed coremod launch orders, remote client and dedicated server combinations, and repeated world changes. Add regression fixtures for specific overlaps found in those runs.
3. Measure long-running AE2 cable scenes, logistical networks and GregTech multiblocks. Check source access, licensing, exact versions and measured costs before writing an adapter. Compare inventories, fluid and energy accounting, production per tick and reload behavior.
4. Expand NEURON, CHRONOS, SPECTRE, VOID or HORIZON only when measurements justify a specific change. Gate experimental work behind WAAAAAGH and test on disposable worlds. Keep simulation order and all gameplay-relevant updates intact.
