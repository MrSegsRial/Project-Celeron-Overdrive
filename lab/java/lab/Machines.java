package lab;

import java.lang.reflect.*;
import java.lang.invoke.*;
import java.lang.management.ManagementFactory;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;

/** Optional powered smelters. Validate all metadata lookups against declaration order. */
final class Machines {
    private final WorldServer world;
    private final Block machine;
    private final Method energy, charge, limit;
    private final List<BlockPos> locations = new ArrayList<>();

    Machines(WorldServer world) throws Exception {
        this.world = world;
        machine = Block.func_149684_b("mekanism:machineblock");
        Class<?> smelter = Class.forName("mekanism.common.tile.TileEntityEnergizedSmelter");
        energy = smelter.getMethod("getEnergy");
        limit = smelter.getMethod("getMaxEnergy");
        charge = smelter.getMethod("setEnergy", double.class);
    }

    void remember(BlockPos pos) { locations.add(pos); }

    // Compare the actual class (patched or original) with ordered metadata lookup.
    static void verifyLookup(Map<String,Object> report) throws Throwable {
        String prefix = "mekanism.common.block.states.BlockStateMachine$";
        Class<?> block = Class.forName(prefix+"MachineBlock"), type = Class.forName(prefix+"MachineType");
        Object[] blocks = Arrays.copyOf(block.getEnumConstants(),4), types = type.getEnumConstants();
        MethodHandle get = MethodHandles.publicLookup().findStatic(type,"get",
                MethodType.methodType(type,block,int.class)).asType(MethodType.methodType(Object.class,Object.class,int.class));
        Field meta = type.getField("meta"), group = type.getField("typeBlock");
        int checked = 0;
        for (Object b : blocks) for (int i=-2;i<18;i++) {
            Object expected = null;
            for (Object value : types) if (meta.getInt(value)==i && group.get(value)==b) {
                expected = value;
                break;
            }
            if ((Object)get.invokeExact(b,i) != expected) throw new AssertionError("machine mapping");
            checked++;
        }
        report.put("lookupChecks",checked);
        List<long[]> measurements = new ArrayList<>();
        com.sun.management.ThreadMXBean vm = (com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
        long tid = Thread.currentThread().getId();
        for (int round=0;round<6;round++) {
            long sum=0, allocated=vm.getThreadAllocatedBytes(tid), start=System.nanoTime();
            for (int i=0;i<200000;i++) {
                Object v = (Object)get.invokeExact(blocks[(i>>4)&3],i&15);
                if (v!=null) sum+=((Enum<?>)v).ordinal();
            }
            long duration=System.nanoTime()-start, bytes=vm.getThreadAllocatedBytes(tid)-allocated;
            if (round>=2) measurements.add(new long[]{duration,bytes,sum});
        }
        report.put("lookup200k_ns_bytes_checksum",measurements);
    }

    void add(BlockPos pos) throws Exception {
        world.func_180501_a(pos,machine.func_176203_a(10),2);
        IInventory tile = (IInventory)world.func_175625_s(pos);
        tile.func_70299_a(0, new ItemStack(Blocks.field_150366_p, 64));
        charge.invoke(tile, limit.invoke(tile));
        locations.add(pos);
    }

    void refill() throws Exception {
        for (BlockPos p : locations) {
            Object tile = world.func_175625_s(p);
            charge.invoke(tile,limit.invoke(tile));
        }
    }

    void measure(Map<String,Object> row) throws Exception {
        double joules = 0;
        int output = 0;
        long hash = 1;
        int lane = -1;
        for (BlockPos p : locations) {
            lane++;
            IInventory inv = (IInventory)world.func_175625_s(p);
            ItemStack stack = inv.func_70301_a(2);
            int n = stack.func_190916_E();
            if (n>0 && stack.func_77973_b()!=Items.field_151042_j) throw new AssertionError("wrong ingot");
            if (n+inv.func_70301_a(0).func_190916_E()!=64) throw new AssertionError("lost ore");
            double stored = (double)energy.invoke(inv);
            if (stored >= (double)limit.invoke(inv)) throw new AssertionError("idle smelter");
            int age = ((Number)row.get("age")).intValue();
            int stage = locations.size()==100 ? 0 : locations.size()==500 ? 1 : 2;
            int prior = stage-(lane<100?0:lane<500?1:2);
            int expected = (prior*((Number)row.get("stageTicks")).intValue()+age)/200;
            if (stored != 20000.0-50.0*age || n!=expected)
                throw new AssertionError("smelter lane "+lane+" made "+n+" with "+stored+" J, expected "+expected+" at "+age);
            joules += stored;
            output += n;
            hash = 31*hash + Double.doubleToLongBits(stored) + n;
        }
        row.put("mekanismIngots",output);
        row.put("mekanismStoredJ",joules);
        row.put("mekanismState",Long.toHexString(hash));
    }
}
