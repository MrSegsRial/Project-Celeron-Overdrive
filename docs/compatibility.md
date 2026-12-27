# Compatibility

Target Minecraft 1.12.2, Java 8 and Forge 14.23.5.2860. Other Forge builds fail the patch version check. The runtime JAR uses SRG names directly. A deobfuscated MCP development launcher is outside the test matrix.

## Vanilla changes

Inspected the 1.12.2 client bytecode from Mojang (SHA-1 `0f275bc1547d01fa5f56ba34bdc87d981ee12daf`) with `javap -c -p` after SRG remapping. Both targets are in `net.minecraft.util.EnumFacing`. Its public `values()` clones the private synthetic array. The following internal reads never publish or mutate that array.

| ID | Method | Evidence and limits |
| --- | --- | --- |
| `void.facing_random` | `func_176741_a(Random)` | Two calls obtain a selection array and its length. The bytecode still invokes the same single bounded RNG call and indexes in declaration order. Client and server. |
| `void.facing_vector` | `func_176737_a(float,float,float)` | The array feeds one read-only loop. Slot usage, branches, vector fields, getters and arithmetic are checked. Iteration order, zero handling, ties and float comparisons remain unchanged. Client method. |

Only the internal `values()` calls become reads of the verified private backing field. The public method still clones. This avoids clone instructions on those paths. JVM escape analysis and workload determine the actual benefit. No pack-wide improvement has been measured.

Any rewrite of the clone pattern, backing field access or target instruction pattern can make the affected patch ineligible. An already optimized method can therefore be skipped independently. A later-loading transformer cannot be inspected in advance. Avoid combining coremods on a valuable save without testing in a copy first.

## Detection

The report checks Forge IDs or selected classpath resources for OptiFine, FoamFix, VanillaFix, BetterFPS, Phosphor, VintageFix, CensoredASM / LoliASM, AI Improvements, Universal Tweaks, Nothirium and MixinBooter. Presence alone does not disable a patch. Shaded, renamed or transformed projects may escape detection. No pairwise mod compatibility certification has been performed.

## Inactive FORGEHEART definitions

These are investigation ideas only. A shared ID such as `gregtech` cannot identify a fork reliably. Require a tested version and a matching target fingerprint before adding support.

| Mod | Forge ID | Candidate to profile | Equivalence check |
| --- | --- | --- | --- |
| GregTech CE / CEu | gregtech | Recipe lookup allocations | Matches, outputs, EU and ticks |
| Mekanism | mekanism | Network traversal scratch objects | Distribution and side rules |
| Applied Energistics 2 | appliedenergistics2 | Storage query allocations | Craft availability and ordering |
| Immersive Engineering | immersiveengineering | Connector lookups | Path losses and routing |
| NuclearCraft | nuclearcraft | Recipe input scans | Heat and processing outputs |
| Thermal Expansion | thermalexpansion | Machine recipe queries | Augments, RF and progress |
| Ender IO | enderio | Conduit candidate lists | Filters and priority |
| Industrial Foregoing | industrialforegoing | Work-area iteration | Visitation order and drops |
| Advanced Rocketry | advancedrocketry | Structure validation | Assembly and invalidation |
| HBM's Nuclear Tech Mod | hbm | Machine input matching | Consumption, radiation and outputs |
| OpenComputers | opencomputers | Component enumeration | Addresses and signal order |

Before implementation, inspect licensed source for the exact build, reproduce the cost, verify behavior against an unmodified baseline, and record supported versions. No third-party optimization code or content mods are bundled.
