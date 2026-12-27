package lab;

import java.lang.reflect.*;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.items.IItemHandler;

/** Additional optional machines in the mixed-mod test. No imports from optional jars. */
final class Factory {
    private Object eu;
    private IItemHandler output, chest;
    private Object ae;

    Factory(WorldServer world, int x, int z) throws Exception {
        if (Loader.isModLoaded("gregtech")) {
            BlockPos pos = new BlockPos(x,24,z);
            world.func_175656_a(pos,Block.func_149684_b("gregtech:machine").func_176223_P());
            Object holder = world.func_175625_s(pos);
            Object samples = Class.forName("gregtech.common.metatileentities.MetaTileEntities").getField("ELECTRIC_FURNACE").get(null);
            Class<?> base = Class.forName("gregtech.api.metatileentity.MetaTileEntity");
            Object oven = holder.getClass().getMethod("setMetaTileEntity",base).invoke(holder,Array.get(samples,1));
            Field power = Class.forName("gregtech.api.metatileentity.TieredMetaTileEntity").getDeclaredField("energyContainer");
            power.setAccessible(true);
            eu = power.get(oven);
            Class<?> storage = Class.forName("gregtech.api.capability.impl.EnergyContainerHandler");
            storage.getMethod("setEnergyStored",long.class).invoke(eu,2048L);
            IItemHandler input = (IItemHandler)base.getMethod("getImportItems").invoke(oven);
            output = (IItemHandler)base.getMethod("getExportItems").invoke(oven);
            if (!input.insertItem(0,new ItemStack(Blocks.field_150347_e,8),false).func_190926_b())
                throw new AssertionError("GT furnace rejected input");
        }
        if (Loader.isModLoaded("appliedenergistics2")) {
            String[] blocks = {"chest","creative_energy_cell","crafting_storage_1k"};
            for (int i=0;i<blocks.length;i++)
                world.func_175656_a(new BlockPos(x+4+i,24,z),Block.func_149684_b("appliedenergistics2:"+blocks[i]).func_176223_P());
            ae = world.func_175625_s(new BlockPos(x+4,24,z));
            chest = (IItemHandler)ae.getClass().getMethod("getInternalInventory").invoke(ae);
            Item cell = Item.func_111206_d("appliedenergistics2:storage_cell_1k");
            if (!chest.insertItem(1,new ItemStack(cell),false).func_190926_b()) throw new AssertionError("AE cell rejected");
        }
    }

    void feed() {
        if (chest!=null && !chest.insertItem(0,new ItemStack(Blocks.field_150347_e,4),false).func_190926_b())
            throw new AssertionError("AE input rejected");
    }

    void measure(Map<String,Object> row) throws Exception {
        if (eu!=null) {
            Class<?> storage = Class.forName("gregtech.api.capability.impl.EnergyContainerHandler");
            row.put("gtStoredEU",storage.getMethod("getEnergyStored").invoke(eu));
            row.put("gtOutput",output.getStackInSlot(0).func_190916_E());
        }
        if (ae!=null) {
            row.put("aePowered",ae.getClass().getMethod("isPowered").invoke(ae));
            row.put("aeInputRemaining",chest.getStackInSlot(0).func_190916_E());
            row.put("aeCell",String.valueOf(chest.getStackInSlot(1).func_77978_p()));
        }
    }
}
