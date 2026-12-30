package dev.mrsegsrial.overdrive.core;

import java.math.BigInteger;
import java.security.MessageDigest;
import net.minecraftforge.common.ForgeVersion;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;
import static dev.mrsegsrial.overdrive.core.PatchRegistry.Engine.*;
import static dev.mrsegsrial.overdrive.core.Settings.Profile.*;

/**
 * Only audited, non-escaping values() reads. The digest covers the complete
 * method including branches, operands and exception table. Debug records and
 * stack maps are ignored for identification only, never stripped from output.
 */
public final class EnumReads extends PatchRegistry.Patch {
    private static final String WORLD = "net.minecraft.world.World";
    private static final String FACE = "net/minecraft/util/EnumFacing";
    private static final String MACHINE = "mekanism/common/block/states/BlockStateMachine$MachineType";
    private final String enumName, fingerprint;

    EnumReads(String id, PatchRegistry.Engine engine, Settings.Profile profile,
              String target, String name, String type, String fingerprint) {
        super(id, engine, profile, target, name,
                "Forge 14.23.5.2859, verified read-only loop" +
                (MACHINE.equals(type) ? ", Mekanism 1.12.2-9.8.3.390" :
                 engine == FORGEHEART ? ", AE2 rv6-stable-7 client" : ""));
        enumName = type;
        this.fingerprint = fingerprint;
    }

    static void register(PatchRegistry registry) {
        registry.register(new EnumReads("void.raw_light", VOID, SAFE, WORLD,
                "func_175638_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/EnumSkyBlock;)I",
                FACE, "ae9f6689797011df1dfec59a449f15743f6273c60d403f63bf874f454621daa4"));
        registry.register(new EnumReads("void.light_removal", VOID, SAFE, WORLD,
                "func_180500_c(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)Z",
                FACE, "c29ad39ad577ad17cdd6a0f2b8b40dfc5388a76e8ac4b0050e64853d7bfe572b"));
        registry.register(new EnumReads("chronos.equipment", CHRONOS, BALANCED,
                "net.minecraft.entity.EntityLivingBase", "func_70071_h_()V",
                "net/minecraft/inventory/EntityEquipmentSlot",
                "47e755c1b243f729013265ce660ee59001133d83198728766c85c78145118591"));
        registry.register(new EnumReads("spectre.flat_faces", SPECTRE, BALANCED,
                "net.minecraft.client.renderer.BlockModelRenderer",
                "func_187497_c(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/block/model/IBakedModel;"
                + "Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;"
                + "Lnet/minecraft/client/renderer/BufferBuilder;ZJ)Z",
                FACE, "7abf341c9371f7085430f6674e325f3ea1da91aedc89a3e29d9fd98ba93297b9"));
        registry.register(new EnumReads("spectre.model_faces", SPECTRE, BALANCED,
                "net.minecraft.client.renderer.BlockModelRenderer",
                "func_187495_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/client/renderer/block/model/IBakedModel;FFFF)V",
                FACE, "7e5ed1311d3085dd64e32c6e487b91a1f4de31f05922b32640e86a03d10164d9"));
        registry.register(new EnumReads("spectre.quad_bounds", SPECTRE, OVERDRIVE,
                "net.minecraft.client.renderer.BlockModelRenderer",
                "func_187494_a(Lnet/minecraft/block/state/IBlockState;[ILnet/minecraft/util/EnumFacing;[FLjava/util/BitSet;)V",
                FACE, "c79e55486843f0be3968ca917a97911116c09e9358e410e14305e41d1a37cfb9"));
    }

    public static void ae2(PatchRegistry r) {
        r.register(new EnumReads("forgeheart.ae2_cable_faces", FORGEHEART, BALANCED,
                "appeng.tile.networking.CableBusTESR", "render(Lappeng/tile/AEBaseTile;DDDFIF)V",
                FACE, "9044d699b9eaa8102d15e62ee90725bee52c1a6da76ece6ab7ee4a6ce22a1e1b"));
    }

    public static void mekanism(PatchRegistry r) {
        r.register(new EnumReads("forgeheart.mek_types", FORGEHEART, BALANCED, MACHINE.replace('/','.'),
                "get(Lmekanism/common/block/states/BlockStateMachine$MachineBlock;I)L"+MACHINE+";",
                MACHINE, "55711df7d3b8ffd6260365aed1cf5f66f7ff5c28239379086dddc598d963ffa5"));
    }

    static String hash(MethodNode m) throws Exception {
        ClassWriter w = new ClassWriter(0);
        w.visit(V1_8, ACC_PUBLIC, "Target", null, "java/lang/Object", null);
        m.accept(w);
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(w.toByteArray());
        return new BigInteger(1, digest).toString(16);
    }

    private static MethodNode find(ClassNode type, String signature) {
        for (MethodNode m : type.methods) if (signature.equals(m.name + m.desc)) return m;
        return null;
    }

    @Override protected byte[] verifiedTransform(byte[] input) throws Exception {
        if (!"14.23.5.2859".equals(ForgeVersion.getVersion())) return null;
        ClassReader reader = new ClassReader(input);
        ClassNode check = new ClassNode();
        reader.accept(check, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        if (!target.equals(check.name.replace('/','.'))) return null;
        MethodNode original = find(check, method);
        if (original == null) return null;
        String actual = hash(original);
        if (!fingerprint.equals(actual)) {
            Bootstrap.LOG.warn("Unexpected method fingerprint for {}: {}", id, actual);
            return null;
        }

        ClassNode type = new ClassNode();
        reader.accept(type, 0);
        MethodNode body = find(type, method);
        String array = "[L" + enumName + ";";
        MethodInsnNode call = null;
        for (AbstractInsnNode insn : body.instructions.toArray()) {
            if (insn.getOpcode() != INVOKESTATIC) continue;
            MethodInsnNode m = (MethodInsnNode) insn;
            if (enumName.equals(m.owner) && "values".equals(m.name) && ("()" + array).equals(m.desc)) {
                if (call != null) return null;
                call = m;
            }
        }
        if (call == null) return null;
        // Capture a private snapshot once. Never use Forge's publicly mutable VALUES field.
        String field = "co$" + id.replace('.', '$');
        for (FieldNode f : type.fields) if (f.name.equals(field)) return null;
        MethodNode init = find(type, "<clinit>()V");
        if (init == null) {
            init = new MethodNode(ACC_STATIC, "<clinit>", "()V", null, null);
            init.instructions.add(new InsnNode(RETURN));
            type.methods.add(init);
        }
        type.fields.add(new FieldNode(ACC_PRIVATE | ACC_STATIC | ACC_FINAL | ACC_SYNTHETIC,field,array,null,null));
        InsnList setup = new InsnList();
        setup.add(new MethodInsnNode(INVOKESTATIC, enumName, "values", "()"+array, false));
        setup.add(new FieldInsnNode(PUTSTATIC, type.name, field, array));
        if (type.name.equals(enumName)) {
            // An enum cannot call values before its constants have been installed.
            AbstractInsnNode end = null;
            for (AbstractInsnNode op : init.instructions.toArray()) {
                if (op.getOpcode() != RETURN) continue;
                if (end != null) return null;
                end = op;
            }
            if (end == null || (type.access & ACC_ENUM) == 0) return null;
            init.instructions.insertBefore(end, setup);
        } else init.instructions.insert(setup);
        init.maxStack = Math.max(1, init.maxStack);
        body.instructions.set(call, new FieldInsnNode(GETSTATIC, type.name, field, array));
        ClassWriter out = new ClassWriter(0);
        type.accept(out);
        return out.toByteArray();
    }
}
