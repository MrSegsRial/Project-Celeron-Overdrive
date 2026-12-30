package lab;

import com.google.gson.GsonBuilder;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.world.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Client-only, independent of the tested mod. Only for the isolated lab launcher. */
@Mod(modid="survivalfixture",name="Survival client fixture",version="1",clientSideOnly=true)
public final class SurvivalClient {
    private boolean started,done;
    private int warm, frames;
    private final long[] times=new long[360];
    private long last, allocated, peak, committed;
    private final Map<String,Object> data=new LinkedHashMap<>();
    private final com.sun.management.ThreadMXBean bean=
            (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    @Mod.EventHandler public void setup(FMLInitializationEvent e) {
        if (Boolean.getBoolean("lab.disposable") && new File("LAB_ONLY").exists())
            MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent e) throws IOException {
        if (e.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.func_71410_x();
        if (!started && mc.field_71462_r instanceof GuiMainMenu) {
            started=true;
            mc.field_71474_y.field_82881_y=false;
            data.put("startupMs",ManagementFactory.getRuntimeMXBean().getUptime());
            Map<String,String> mods=new TreeMap<>();
            for (ModContainer mod:Loader.instance().getActiveModList()) mods.put(mod.getModId(),mod.getVersion());
            data.put("mods",mods);
            mc.func_71371_a("lab","lab",new WorldSettings(731081L,GameType.CREATIVE,false,false,WorldType.field_77138_c).func_77166_b());
        } else if (!done && started && mc.field_71439_g!=null && mc.field_71441_e!=null && mc.field_71462_r==null) {
            if (++warm==1) data.put("worldReadyMs",ManagementFactory.getRuntimeMXBean().getUptime());
            if (warm==10) {
                mc.field_71439_g.func_71165_d("/gamerule doMobSpawning false");
                mc.field_71439_g.func_71165_d("/gamerule doDaylightCycle false");
                mc.field_71439_g.func_71165_d("/time set 6000");
                mc.field_71439_g.func_71165_d("/tp @p 96.5 5 -390.5 180 10");
            }
            if (frames==times.length) {
                done=true;
                data.put("framesNs",times);
                data.put("clientBytes",bean.getThreadAllocatedBytes(Thread.currentThread().getId())-allocated);
                data.put("peakFrameHeap",peak);
                data.put("peakFrameCommitted",committed);
                data.put("xyz",Arrays.asList(mc.field_71439_g.field_70165_t,mc.field_71439_g.field_70163_u,mc.field_71439_g.field_70161_v));
                data.put("yawPitch",Arrays.asList(mc.field_71439_g.field_70177_z,mc.field_71439_g.field_70125_A));
                data.put("entities",mc.field_71441_e.field_72996_f.size());
                data.put("tiles",mc.field_71441_e.field_147482_g.size());
                try (Writer out=new FileWriter("lab.json")) {
                    new GsonBuilder().create().toJson(data,out);
                }
                mc.field_71441_e.func_72882_A();
                mc.func_71353_a(null,"Finished");
                mc.func_71400_g();
            }
        }
    }

    @SubscribeEvent public void frame(TickEvent.RenderTickEvent e) {
        if (done || e.phase!=TickEvent.Phase.END || warm<120 || frames==times.length) return;
        long now=System.nanoTime();
        if (last==0) {
            allocated=bean.getThreadAllocatedBytes(Thread.currentThread().getId());
        } else times[frames++]=now-last;
        last=now;
        Runtime vm=Runtime.getRuntime();
        peak=Math.max(peak,vm.totalMemory()-vm.freeMemory());
        committed=Math.max(committed,vm.totalMemory());
    }
}
