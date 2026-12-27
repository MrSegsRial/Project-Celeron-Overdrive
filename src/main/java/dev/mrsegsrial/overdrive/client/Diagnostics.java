package dev.mrsegsrial.overdrive.client;

import dev.mrsegsrial.overdrive.Overdrive;
import dev.mrsegsrial.overdrive.core.*;
import dev.mrsegsrial.overdrive.watchdog.Watchdog;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.*;
import java.util.List;
import org.lwjgl.input.Keyboard;

public final class Diagnostics implements Overdrive.SideSetup {
    private final KeyBinding hud = binding("hud", Keyboard.KEY_F8);
    private final KeyBinding record = binding("benchmark", Keyboard.KEY_F9);
    private Watchdog watchdog;
    private boolean visible, inWorld;
    private long refreshed;
    private List<String> lines;

    private static KeyBinding binding(String name, int key) {
        return new KeyBinding("key.celeronoverdrive." + name, key, "key.categories.celeronoverdrive");
    }

    public void install(Watchdog watchdog) {
        this.watchdog = watchdog;
        ClientRegistry.registerKeyBinding(hud);
        ClientRegistry.registerKeyBinding(record);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent public void key(InputEvent.KeyInputEvent event) {
        if (hud.func_151468_f()) visible = !visible;
        if (record.func_151468_f() && Minecraft.func_71410_x().field_71441_e != null) {
            watchdog.toggle();
            visible = true;
            lines = null;
        }
    }

    private World budgetWorld;
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        World world = Minecraft.func_71410_x().field_71441_e;
        if (world != budgetWorld) {
            budgetWorld = world;
            WaterMotes.budget = null;
            if (world != null) for (PatchRegistry.Entry patch : Bootstrap.registry.snapshot()) {
                if (patch.id.equals("spectre.water_motes") && patch.state==PatchRegistry.State.APPLIED) {
                    WaterMotes.owner = Thread.currentThread();
                    WaterMotes.budget = new MoteBudget(Bootstrap.settings.waterMotesPerTick);
                }
            }
        }
        if (WaterMotes.budget!=null) WaterMotes.budget.tick();
    }

    private static int counter(String value) {
        try { return Integer.parseInt(value); }
        catch (NumberFormatException unavailable) { return -1; }
    }

    private void sample(Minecraft mc) {
        String text=mc.field_71438_f.func_72723_d();
        int end=text.indexOf('/');
        int entities=text.startsWith("E: ") && end>3 ? counter(text.substring(3,end)) : -1;
        watchdog.renderSample(entities,counter(mc.field_71452_i.func_78869_b()));
    }

    @SubscribeEvent public void render(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        World world = Minecraft.func_71410_x().field_71441_e;
        if (world != null) {
            if (WaterMotes.budget!=null) WaterMotes.budget.frame(System.nanoTime());
            if (Bootstrap.settings.renderDiagnostics && watchdog.renderSampleDue(System.nanoTime()))
                sample(Minecraft.func_71410_x());
            MoteBudget b = WaterMotes.budget;
            watchdog.frame(world.field_72996_f.size(), world.field_147482_g.size(),
                    b==null ? 0 : b.reduced, b==null ? 0 : b.limit);
            inWorld = true;
        } else if (inWorld) {
            watchdog.disconnect();
            inWorld = false;
            lines = null;
        }
    }

    @SubscribeEvent public void draw(RenderGameOverlayEvent.Post event) {
        if (!visible || event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        long now = System.nanoTime();
        if (lines == null || now - refreshed >= 500_000_000L) {
            lines = watchdog.display(Minecraft.func_175610_ah());
            refreshed = now;
        }
        Minecraft mc = Minecraft.func_71410_x();
        int y = 5;
        for (String line : lines) {
            mc.field_71466_p.func_175063_a(line, 5, y, y == 5 ? 0x66ffdd : 0xffffff);
            y += 10;
        }
    }
}
