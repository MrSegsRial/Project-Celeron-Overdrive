package lab;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Opt-in lab scene only. Commands are sent to the disposable integrated world. */
@Mod(modid="surveyscene",name="Machine survey",version="1",clientSideOnly=true)
public final class Survey {
    private int age;
    @Mod.EventHandler public void setup(FMLInitializationEvent e) {
        if (Boolean.getBoolean("lab.disposable") && new File("LAB_ONLY").isFile())
            MinecraftForge.EVENT_BUS.register(this);
    }
    @SubscribeEvent public void scene(TickEvent.ClientTickEvent e) {
        if (e.phase!=TickEvent.Phase.END || age>=100) return;
        Minecraft mc=Minecraft.func_71410_x();
        if (!mc.func_71387_A() || mc.field_71439_g==null || mc.field_71441_e==null || mc.field_71462_r!=null) return;
        ++age;
        if (age==45) {
            mc.field_71439_g.func_71165_d("/fill 88 4 -399 95 7 -399 appliedenergistics2:drive 2");
            mc.field_71439_g.func_71165_d("/fill 97 4 -399 104 7 -399 hbm:machine_electric_furnace_off 2");
        }
        if (age==100) mc.field_71439_g.func_71165_d("/overdrive start 10");
    }
}
