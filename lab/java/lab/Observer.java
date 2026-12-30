package lab;

import java.io.*;
import java.lang.management.*;
import java.util.*;
import com.google.gson.GsonBuilder;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.init.*;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.FMLServerStartedEvent;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Test-only Forge observer. Never distribute in a production installation. */
@Mod(modid="reclamationlab", name="Reclamation laboratory", version="1", acceptableRemoteVersions="*")
public final class Observer {
    private final int[] sizes = {100, 500, 1000};
    private final List<Map<String,Object>> windows = new ArrayList<>();
    private final int warm = Integer.getInteger("lab.warm", 60);
    private final int length = Integer.getInteger("lab.length", 80);
    private final int repeats = Integer.getInteger("lab.repeats", 2);
    private final long[] nanos = new long[length], bytes = new long[length];
    private final com.sun.management.ThreadMXBean bean =
        (com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
    private final Map<String,Object> report = new LinkedHashMap<>();
    private MinecraftServer server;
    private WorldServer world;
    private int x, z, stage, age, index;
    private long start, allocated, first, gc, collections;
    private boolean ready, done;
    private final List<EntityArmorStand> stands = new ArrayList<>();
    private Machines machines;
    private Factory factory;

    private long firstChunk, lastChunk, peakHeap, peakCommitted;
    private int chunks;

    @Mod.EventHandler public void loading(net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent e) {
        if (Boolean.getBoolean("lab.disposable") && new File("LAB_ONLY").isFile()) {
            MinecraftForge.EVENT_BUS.register(new StartupChunks());
        }
    }
    public final class StartupChunks {
        @SubscribeEvent public void load(net.minecraftforge.event.world.ChunkEvent.Load event) {
            if (server!=null || event.getWorld().field_72995_K) return;
            lastChunk=System.nanoTime();
            if (chunks++==0) firstChunk=lastChunk;
        }
    }

    @Mod.EventHandler public void boot(FMLServerStartedEvent e) {
        if (!Boolean.getBoolean("lab.disposable") || !new File("LAB_ONLY").isFile()) return;
        server = FMLCommonHandler.instance().getMinecraftServerInstance();
        world = server.func_71218_a(0);
        BlockPos spawn = world.func_175694_M();
        x = spawn.func_177958_n() - 32;
        z = spawn.func_177952_p() - 32;
        world.func_82736_K().func_82764_b("doMobSpawning","false");
        report.put("startupMs", ManagementFactory.getRuntimeMXBean().getUptime());
        report.put("startupChunks",chunks);
        report.put("startupChunkLoadsPerSecond",lastChunk>firstChunk ? (chunks-1)*1e9/(lastChunk-firstChunk) : null);
        report.put("origin", Arrays.asList(x,z));
        report.put("maxHeapBytes", Runtime.getRuntime().maxMemory());
        report.put("warmupTicksPerSize", warm);
        report.put("variant", System.getProperty("lab.variant"));
        report.put("java", System.getProperty("java.version"));
        Map<String,String> mods = new TreeMap<>();
        for (ModContainer mod : Loader.instance().getActiveModList()) mods.put(mod.getModId(), mod.getVersion());
        report.put("mods", mods);
        report.put("windows", windows);
        report.put("averageFps", null);
        report.put("frameIntervals", null);
        if (Boolean.getBoolean("lab.tech")) {
            try {
                Machines.verifyLookup(report);
                if (Boolean.getBoolean("lab.reload")) {
                    machines = new Machines(world);
                    for (int i=0;i<1000;i++) machines.remember(pos(i,18));
                    Map<String,Object> state = new LinkedHashMap<>();
                    state.put("age", Integer.getInteger("lab.saveAge"));
                    state.put("stageTicks", warm+length*repeats);
                    machines.measure(state);
                    try (Writer w = new FileWriter("reload.json")) {
                        new GsonBuilder().create().toJson(state,w);
                    }
                    server.func_71263_m();
                    return;
                }
            } catch (Throwable error) { throw new IllegalStateException(error); }
        }
        MinecraftForge.EVENT_BUS.register(this);
    }

    private BlockPos pos(int i, int y) { return new BlockPos(x + 2*(i%32), y, z + 2*(i/32)); }
    private IInventory inv(int i, int y) { return (IInventory)world.func_175625_s(pos(i,y)); }

    @Mod.EventHandler public void stopping(net.minecraftforge.fml.common.event.FMLServerStoppingEvent e) throws Exception {
        if (!done || machines == null) return;
        Map<String,Object> saved = new LinkedHashMap<>();
        saved.put("age", age);
        saved.put("stageTicks", warm+length*repeats);
        machines.measure(saved);
        try (Writer w = new FileWriter("save.json")) {
            new GsonBuilder().create().toJson(saved,w);
        }
    }

    private void build() throws Exception {
        if (Boolean.getBoolean("lab.tech")) {
            if (factory==null) factory = new Factory(world,x,z);
            if (machines==null) machines = new Machines(world);
            else machines.refill();
        }
        for (int i = stage == 0 ? 0 : sizes[stage-1]; i < sizes[stage]; i++) {
            world.func_180501_a(pos(i, 6), Blocks.field_150460_al.func_176223_P(), 2);
            inv(i,6).func_70299_a(0, new ItemStack(Blocks.field_150366_p, 64));
            inv(i,6).func_70299_a(1, new ItemStack(Items.field_151044_h, 4));
            world.func_180501_a(pos(i, 9), Blocks.field_150367_z.func_176223_P(), 2);
            world.func_180501_a(pos(i,10), Blocks.field_150438_bZ.func_176223_P(), 2);
            for (int slot=0;slot<5;slot++) inv(i,10).func_70299_a(slot, new ItemStack(Blocks.field_150347_e,64));
            if (machines!=null) machines.add(pos(i,18));
            if (i%5 == 0) {
                world.func_180501_a(pos(i,14), Blocks.field_150379_bu.func_176223_P(), 2);
                EntityArmorStand stand = new EntityArmorStand(world, x+2*(i%32)+1.5,4,z+2*(i/32)+.5);
                stands.add(stand);
                world.func_72838_d(stand);
            }
        }
        age = 0;
        ready = true;
        System.out.println("LAB built " + sizes[stage]);
    }

    private long gc(boolean time) {
        long sum = 0;
        for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans())
            sum += time ? b.getCollectionTime() : b.getCollectionCount();
        return sum;
    }
    private long allocated() { return bean.getThreadAllocatedBytes(Thread.currentThread().getId()); }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void begin(TickEvent.ServerTickEvent event) throws Exception {
        if (done || event.phase != TickEvent.Phase.START) return;
        // An empty dedicated world stops ticking tiles after 300 ticks. Keep this fixture awake.
        world.func_82742_i();
        if (!ready) build();
        if (age == 0) for (EntityArmorStand stand : stands) {
            stand.func_184201_a(EntityEquipmentSlot.MAINHAND,new ItemStack(Blocks.field_150347_e,stage+1));
        }
        if (factory!=null && age==40) factory.feed();
        if (age >= warm && index == 0) {
            gc = gc(true);
            collections = gc(false);
            first = System.nanoTime();
        }
        allocated = allocated();
        start = System.nanoTime();
        if (age%10 == 0) for (int i=0;i<sizes[stage];i+=5)
            world.func_175656_a(pos(i,15), (age%20 == 0 ? Blocks.field_150451_bX : Blocks.field_150350_a).func_176223_P());
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void end(TickEvent.ServerTickEvent event) throws Exception {
        if (event.phase != TickEvent.Phase.END) return;
        if (done) {
            // A queued server stop can finish an in-progress batch of catch-up ticks.
            age++;
            return;
        }
        long end = System.nanoTime();
        Runtime vm=Runtime.getRuntime();
        peakHeap=Math.max(peakHeap,vm.totalMemory()-vm.freeMemory());
        peakCommitted=Math.max(peakCommitted,vm.totalMemory());
        if (++age <= warm) return;
        nanos[index] = end-start;
        bytes[index] = allocated()-allocated;
        if (++index != length) return;
        index = 0;
        Map<String,Object> row = new LinkedHashMap<>();
        windows.add(row);
        row.put("lanes", sizes[stage]);
        row.put("tickNs", nanos.clone());
        row.put("serverThreadBytes", bytes.clone());
        row.put("tps", (length-1)*1e9/(start-first));
        row.put("gcMs", gc(true)-gc);
        row.put("gcCount", gc(false)-collections);
        row.put("heapCommitted",vm.totalMemory());
        row.put("peakTickHeap",peakHeap);
        row.put("peakTickCommitted",peakCommitted);
        row.put("heapUsed", Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
        long hash = 1;
        int ingots = 0, transfers = 0, fuel = 0, active = 0;
        for (int i=0;i<sizes[stage];i++) {
            IInventory oven = inv(i,6);
            int count = oven.func_70301_a(2).func_190916_E();
            if (count>0 && oven.func_70301_a(2).func_77973_b()!=Items.field_151042_j) throw new AssertionError("output");
            if (count + oven.func_70301_a(0).func_190916_E() != 64) throw new AssertionError("ore");
            ingots += count;
            fuel += 4-oven.func_70301_a(1).func_190916_E();
            int moved = 0, remaining = 0;
            for (int j=0;j<9;j++) moved += inv(i,9).func_70301_a(j).func_190916_E();
            for (int j=0;j<5;j++) remaining += inv(i,10).func_70301_a(j).func_190916_E();
            if (remaining+moved!=320) throw new AssertionError("transfer");
            transfers += moved;
            int laneAge = age + (stage - (i<100 ? 0 : i<500 ? 1 : 2))*(warm+length*repeats);
            if (count != laneAge/200 || moved != (laneAge+7)/8)
                throw new AssertionError("unexpected lane "+i+" at "+laneAge+" ticks: "+count+" ingots, "+moved+" transfers");
            if (moved>0 && oven.func_174887_a_(0)>0) active++;
            for (int n : new int[]{count,moved,oven.func_174887_a_(0),oven.func_174887_a_(2)}) hash=31*hash+n;
        }
        System.out.println("LAB age="+age+" lanes="+sizes[stage]+" active="+active+" ingots="+ingots+" fuel="+fuel+" transfers="+transfers+" origin="+x+","+z);
        long light = 1;
        for (int i=0;i<stands.size();i++) {
            ItemStack held = stands.get(i).func_184582_a(EntityEquipmentSlot.MAINHAND);
            if (held.func_190916_E()!=stage+1) throw new AssertionError("equipment change lost");
            BlockPos lamp = pos(i*5,14);
            for (int dx=-1;dx<=1;dx++) for (int dy=-1;dy<=1;dy++) for (int dz=-1;dz<=1;dz++)
                light = 31*light + world.func_175642_b(EnumSkyBlock.BLOCK,lamp.func_177982_a(dx,dy,dz));
        }
        row.put("lightHash", Long.toHexString(light));
        row.put("loadedEntities", world.field_72996_f.size());
        row.put("tiles", world.field_147482_g.size());
        row.put("age", age);
        row.put("stageTicks", warm+length*repeats);
        if (machines!=null) machines.measure(row);
        if (factory!=null) factory.measure(row);
        row.put("active", active);
        row.put("ingots", ingots);
        row.put("coal", fuel);
        row.put("transfers", transfers);
        row.put("stateHash", Long.toHexString(hash));
        if (age == warm + length*repeats) {
            ready = false;
            if (++stage == sizes.length) {
                done = true;
                try (Writer w = new FileWriter("lab.json")) {
                    new GsonBuilder().serializeNulls().create().toJson(report,w);
                }
                server.func_71263_m();
            }
        }
    }
}
