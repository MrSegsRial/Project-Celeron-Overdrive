package dev.mrsegsrial.overdrive.core;

import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.objectweb.asm.Opcodes.*;
import net.minecraftforge.common.ForgeVersion;

/** Read the same array that values() clones, only where the result cannot escape. */
final class FacingPatch extends PatchRegistry.Patch {
    private static final String OWNER = "net/minecraft/util/EnumFacing";
    private static final String FACE = "L" + OWNER + ";";
    private static final String ARRAY = "[" + FACE;
    private final boolean vector;

    private FacingPatch(boolean vector) {
        super(vector ? "void.facing_vector" : "void.facing_random", PatchRegistry.Engine.VOID,
                vector ? Settings.Profile.BALANCED : Settings.Profile.SAFE, OWNER.replace('/', '.'),
                (vector ? "func_176737_a(FFF)" : "func_176741_a(Ljava/util/Random;)") + FACE,
                "Forge 14.23.5.2860, vanilla SRG instruction shape and private values clone");
        this.vector = vector;
    }

    static void register(PatchRegistry registry) {
        registry.register(new FacingPatch(false));
        registry.register(new FacingPatch(true));
    }

    @Override protected byte[] verifiedTransform(byte[] input) {
        if (!"14.23.5.2860".equals(ForgeVersion.getVersion())) return null;
        ClassNode node = new ClassNode();
        new ClassReader(input).accept(node, 0);
        if (!OWNER.equals(node.name) || (node.access & ACC_ENUM) == 0) return null;
        MethodNode values = find(node, "values()" + ARRAY);
        MethodNode target = find(node, method);
        if (values == null || target == null) return null;
        List<AbstractInsnNode> clone = code(values);
        if (!shape(clone, GETSTATIC, INVOKEVIRTUAL, CHECKCAST, ARETURN)) return null;
        FieldInsnNode backing = (FieldInsnNode) clone.get(0);
        if (!OWNER.equals(backing.owner) || !ARRAY.equals(backing.desc)
                || !call(clone.get(1), ARRAY, "clone", "()Ljava/lang/Object;")
                || !ARRAY.equals(((TypeInsnNode) clone.get(2)).desc)) return null;
        boolean found = false;
        for (FieldNode field : node.fields) {
            if (field.name.equals(backing.name) && ARRAY.equals(field.desc)
                    && field.access == (ACC_PRIVATE | ACC_STATIC | ACC_FINAL | ACC_SYNTHETIC)) found = true;
        }
        if (!found) return null;

        List<AbstractInsnNode> ops = code(target);
        if (vector ? !vectorLoop(ops) : !randomChoice(ops)) return null;
        for (int index : vector ? new int[]{4} : new int[]{0, 2}) {
            target.instructions.set(ops.get(index), new FieldInsnNode(GETSTATIC, OWNER, backing.name, ARRAY));
        }
        // Both instructions push exactly one EnumFacing[]. Frames and max stack remain valid.
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private static MethodNode find(ClassNode type, String signature) {
        for (MethodNode m : type.methods)
            if (signature.equals(m.name + m.desc) && m.access == (ACC_PUBLIC | ACC_STATIC)
                    && m.tryCatchBlocks.isEmpty()) return m;
        return null;
    }

    private static List<AbstractInsnNode> code(MethodNode method) {
        List<AbstractInsnNode> ops = new ArrayList<>();
        for (AbstractInsnNode i = method.instructions.getFirst(); i != null; i = i.getNext())
            if (i.getOpcode() >= 0) ops.add(i);
        return ops;
    }

    private static boolean shape(List<AbstractInsnNode> ops, int... expected) {
        if (ops.size() != expected.length) return false;
        for (int i = 0; i < expected.length; i++) if (ops.get(i).getOpcode() != expected[i]) return false;
        return true;
    }

    private static boolean call(AbstractInsnNode insn, String owner, String name, String desc) {
        MethodInsnNode m = (MethodInsnNode) insn;
        return owner.equals(m.owner) && name.equals(m.name) && desc.equals(m.desc) && !m.itf;
    }

    private static boolean randomChoice(List<AbstractInsnNode> ops) {
        return shape(ops, INVOKESTATIC, ALOAD, INVOKESTATIC, ARRAYLENGTH, INVOKEVIRTUAL, AALOAD, ARETURN)
                && ((VarInsnNode) ops.get(1)).var == 0
                && call(ops.get(0), OWNER, "values", "()" + ARRAY)
                && call(ops.get(2), OWNER, "values", "()" + ARRAY)
                && call(ops.get(4), "java/util/Random", "nextInt", "(I)I");
    }

    private static boolean vectorLoop(List<AbstractInsnNode> ops) {
        if (!shape(ops, GETSTATIC, ASTORE, LDC, FSTORE, INVOKESTATIC, ASTORE, ALOAD, ARRAYLENGTH,
                ISTORE, ICONST_0, ISTORE, ILOAD, ILOAD, IF_ICMPGE, ALOAD, ILOAD, AALOAD, ASTORE,
                FLOAD, ALOAD, GETFIELD, INVOKEVIRTUAL, I2F, FMUL,
                FLOAD, ALOAD, GETFIELD, INVOKEVIRTUAL, I2F, FMUL, FADD,
                FLOAD, ALOAD, GETFIELD, INVOKEVIRTUAL, I2F, FMUL, FADD,
                FSTORE, FLOAD, FLOAD, FCMPL, IFLE, FLOAD, FSTORE, ALOAD, ASTORE, IINC, GOTO, ALOAD, ARETURN)
                || !call(ops.get(4), OWNER, "values", "()" + ARRAY)) return false;
        FieldInsnNode north = (FieldInsnNode) ops.get(0);
        IincInsnNode step = (IincInsnNode) ops.get(47);
        if (!OWNER.equals(north.owner) || !"NORTH".equals(north.name) || !FACE.equals(north.desc)
                || !Float.valueOf(Float.MIN_VALUE).equals(((LdcInsnNode) ops.get(2)).cst)
                || step.var != 7 || step.incr != 1) return false;
        String vec = "net/minecraft/util/math/Vec3i";
        int[] reads = {20, 26, 33};
        String[] getters = {"func_177958_n", "func_177956_o", "func_177952_p"};
        for (int axis = 0; axis < reads.length; axis++) {
            FieldInsnNode field = (FieldInsnNode) ops.get(reads[axis]);
            if (!OWNER.equals(field.owner) || !"field_176756_m".equals(field.name)
                    || !("L" + vec + ";").equals(field.desc)
                    || !call(ops.get(reads[axis] + 1), vec, getters[axis], "()I")) return false;
        }
        // The array lives in slot 5, used only for ARRAYLENGTH and AALOAD.
        int[] slots = {3,4,5,5,6,7,7,6,5,7,8,0,8,1,8,2,8,9,9,4,9,4,8,3,3};
        int i = 0;
        for (AbstractInsnNode op : ops)
            if (op instanceof VarInsnNode && ((VarInsnNode) op).var != slots[i++]) return false;
        return jumpsTo(ops, 13, 49) && jumpsTo(ops, 42, 47) && jumpsTo(ops, 48, 11);
    }

    private static boolean jumpsTo(List<AbstractInsnNode> ops, int from, int to) {
        AbstractInsnNode dst = ((JumpInsnNode) ops.get(from)).label;
        while (dst != null && dst.getOpcode() < 0) dst = dst.getNext();
        return dst == ops.get(to);
    }
}
