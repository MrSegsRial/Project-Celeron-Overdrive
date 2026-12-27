package lab;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleSuspend;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Disposable integrated-client queue stress. Motes in air expire on update. */
@Mod(modid="phantommotes", name="Particle fixture", version="1", clientSideOnly=true)
public final class ParticleFixture {
    private final ParticleSuspend.Factory factory = new ParticleSuspend.Factory();
    @Mod.EventHandler public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent e) {
        if (e.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.func_71410_x();
        if (mc.field_71439_g==null || mc.field_71441_e==null || !mc.func_71387_A() || mc.func_147113_T()) return;
        for (int i=0;i<96;i++) {
            mc.field_71452_i.func_78873_a(factory.func_178902_a(7,mc.field_71441_e,
                    mc.field_71439_g.field_70165_t+(i%12-6)*0.15, mc.field_71439_g.field_70163_u+1+(i/12)*0.15,
                    mc.field_71439_g.field_70161_v+2,0,0,0));
        }
    }
}
