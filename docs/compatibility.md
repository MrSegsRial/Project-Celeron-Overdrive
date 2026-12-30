# Compatibility

Target Minecraft 1.12.2, Java 8 and Forge 14.23.5.2859. Other Forge builds fail the patch version check. The runtime JAR uses SRG names directly. A deobfuscated MCP development launcher is outside the test matrix.

## Vanilla changes

Inspected the 1.12.2 client bytecode from Mojang (SHA-1 `0f275bc1547d01fa5f56ba34bdc87d981ee12daf`) with `javap -c -p` after SRG remapping. Both targets are in `net.minecraft.util.EnumFacing`. Its public `values()` clones the private synthetic array. The following internal reads never publish or mutate that array.

| ID | Method | Evidence and limits |
| --- | --- | --- |
| `void.facing_random` | `func_176741_a(Random)` | Two calls obtain a selection array and its length. The bytecode still invokes the same single bounded RNG call and indexes in declaration order. Client and server. |
| `void.facing_vector` | `func_176737_a(float,float,float)` | The array feeds one read-only loop. Slot usage, branches, vector fields, getters and arithmetic are checked. Iteration order, zero handling, ties and float comparisons remain unchanged. Client method. |

Only the internal `values()` calls become reads of the verified private backing field. The public method still clones. This avoids clone instructions on those paths. JVM escape analysis and workload determine the actual benefit. No pack-wide improvement has been measured.

Any rewrite of the clone pattern, backing field access or target instruction pattern can make the affected patch ineligible. An already optimized method can therefore be skipped independently. A later-loading transformer cannot be inspected in advance. Avoid combining coremods on a valuable save without testing in a copy first.

## Detection

The report checks Forge IDs or selected classpath resources for OptiFine, FoamFix, VanillaFix, BetterFPS, Phosphor, VintageFix, CensoredASM / LoliASM, AI Improvements, Universal Tweaks, Nothirium MixinBooter, ConfigAnytime, MixinBootstrap, RenderLib, Entity Culling and spark. Presence alone does not disable a patch. Shaded, renamed or transformed projects may escape detection. No pairwise mod compatibility certification has been performed.

## Other FORGEHEART investigations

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

## Additional patch inventory since Awakening

All require Forge 14.23.5.2859 and a matching method fingerprint. Use patch.<id>=false and restart to veto any single patch. Each replaces a private read-only enum iteration or length query with one class-local snapshot. Mods that extend enums at runtime should disable the affected patch. See the benchmark report for combined measurements.

| ID | Minimum | Exact target | Scope and validation |
|---|---|---|---|
| void.raw_light | SAFE | World.func_175638_a | Neighbor light scan. Lamp digest comparison |
| void.light_removal | SAFE | World.func_180500_c | Removal flood fill. Same order and lamp checks |
| chronos.equipment | BALANCED | EntityLivingBase.func_70071_h_ | Slot iteration. Armor stand equipment checks |
| forgeheart.mek_types | BALANCED | mekanism.common.block.states.BlockStateMachine$MachineType.get(MachineBlock,int) | Only 1.12.2-9.8.3.390. 80 lookups and powered smelters |
| spectre.quad_bounds | OVERDRIVE | BlockModelRenderer.func_187494_a | Client only. Length query, transformed instruction checks |

Mekanism's basic machine update checks its machine type when disabled blocks are destroyed. The metadata lookup clones a 39-entry array. The patch keeps the scan and first-match behavior. No recipe, transport, fluid or energy code changes. GregTech CEu already caches recipe state and some facing lookups. AE2 grid storage depends on live invalidation. No additional cache was justified. Secondary adapters remain inactive.

## Phantom additions

These targets are client-only on 1.12.2 Forge 14.23.5.2859. Each has its own patch.<id> veto. The first three use the same non-escaping snapshot and method digest checks as the Reclamation loops. No renderer, shader or texture library is installed.

| ID | Minimum | Target | Validation and limits |
|---|---|---|---|
| spectre.flat_faces | BALANCED | net.minecraft.client.renderer.BlockModelRenderer.func_187497_c | One six-face loop in flat lighting. Checked Forge bytecode and integrated launch. Lighting, visibility checks and the final null-face call stay intact. No gain when another renderer bypasses this path. |
| spectre.model_faces | BALANCED | net.minecraft.client.renderer.BlockModelRenderer.func_187495_a | One six-face model loop. Real Forge method transformed and loaded. Does not cache quads or GL state. |
| forgeheart.ae2_cable_faces | BALANCED | appeng.tile.networking.CableBusTESR.render(AEBaseTile,double,double,double,float,int,float) | AE2 rv6-stable-7 only. Preserves all six getPart calls and dynamic render arguments. 4,096 mask checks and real client load. No complete cable scene or shader validation. |
| spectre.water_motes | OVERDRIVE plus explicit true | net.minecraft.client.particle.ParticleManager.func_78873_a | Exact Forge queue instructions including null guard. Only the vanilla ParticleSuspend class on the client thread is limited. F8 and F9 stress fixture. A pack reusing that exact ambient effect for signals should keep this off. |

## SURVIVAL runtime matrix

See the [2859 test matrix](survival.md). A visible OptiFine transformer and the corresponding class delta veto the block model or particle patch before any rewrite. These checks cover the G6 pre1 paths `patch/bvo.class.xdelta` and `patch/btg.class.xdelta`. Strict method verification still applies to other targets. This is a precaution against renderer overlap, not a guarantee about later bytecode edits.

## Historical 2860 runtime matrix through PHANTOM

| Installation | Observed coverage |
|---|---|
| Forge 2860 without optional mods | Dedicated server lab and individual vetoes. No forced client dependencies. |
| BetterFps 1.4.8 | Software-rendered singleplayer, F8 and F9 with the water budget on and off. |
| BetterFps 1.4.8 plus AE2 rv6-stable-7 | Client applied both model loops, quad bounds, water budget and cable renderer. |
| Mekanism 1.12.2-9.8.3.390, AE2 rv6-stable-7, GTCEu 2.8.10-beta and CodeChickenLib 3.2.3.358 | Dedicated fixture. See the test report. Duplicate copper and tin recipe warnings preclude general recipe compatibility claims. |
| OptiFine, Nothirium, VanillaFix and other detected projects | Untested. Strict input checks can reject earlier rewrites. Later transformations and alternate renderers remain outside the guard. |
| Other Mekanism or AE2 builds | No adapter registration for different version strings. Covered by gating tests, no unsupported-build runtime certification. |

The AE2 method was inspected in the LGPL-licensed rv6-1.12 source and verified against the released JAR. The adapter uses the project's own loop transformation. Neither AE2 implementation code nor any content JAR is distributed. The lab reads a local copy at test time.
