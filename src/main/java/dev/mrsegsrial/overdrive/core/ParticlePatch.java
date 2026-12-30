package dev.mrsegsrial.overdrive.core;

import net.minecraftforge.common.ForgeVersion;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import static org.objectweb.asm.Opcodes.*;

/** Preserve Forge's null guard and route just its queue insertion through the client budget. */
final class ParticlePatch extends PatchRegistry.Patch {
    static final String ID = "spectre.water_motes";
    ParticlePatch() {
        super(ID, PatchRegistry.Engine.SPECTRE, Settings.Profile.OVERDRIVE,
                "net.minecraft.client.particle.ParticleManager",
                "func_78873_a(Lnet/minecraft/client/particle/Particle;)V",
                "Forge 14.23.5.2859 unmodified null guard and particle queue, opt-in");
    }

    protected byte[] verifiedTransform(byte[] input) {
        if (!"14.23.5.2859".equals(ForgeVersion.getVersion())) return null;
        ClassNode type = new ClassNode();
        new ClassReader(input).accept(type,0);
        if (!target.equals(type.name.replace('/','.'))) return null;
        for (MethodNode m:type.methods) {
            if (!method.equals(m.name+m.desc) || m.access!=ACC_PUBLIC || !m.tryCatchBlocks.isEmpty()) continue;
            List<AbstractInsnNode> ops = new ArrayList<>();
            for (AbstractInsnNode op:m.instructions.toArray()) if (op.getOpcode()>=0) ops.add(op);
            int[] expected = {ALOAD,IFNONNULL,RETURN,ALOAD,GETFIELD,ALOAD,INVOKEINTERFACE,POP,RETURN};
            if (ops.size()!=expected.length) return null;
            for (int i=0;i<expected.length;i++) if (ops.get(i).getOpcode()!=expected[i]) return null;
            AbstractInsnNode dest = ((JumpInsnNode)ops.get(1)).label;
            while (dest!=null && dest.getOpcode()<0) dest=dest.getNext();
            if (dest!=ops.get(3) || ((VarInsnNode)ops.get(0)).var!=1 || ((VarInsnNode)ops.get(3)).var!=0
                    || ((VarInsnNode)ops.get(5)).var!=1) return null;
            FieldInsnNode q = (FieldInsnNode)ops.get(4);
            MethodInsnNode add = (MethodInsnNode)ops.get(6);
            if (!type.name.equals(q.owner) || !"field_187241_h".equals(q.name) || !"Ljava/util/Queue;".equals(q.desc)
                    || !"java/util/Queue".equals(add.owner) || !"add".equals(add.name)
                    || !"(Ljava/lang/Object;)Z".equals(add.desc)) return null;
            m.instructions.set(add,new MethodInsnNode(INVOKESTATIC,"dev/mrsegsrial/overdrive/client/WaterMotes",
                    "enqueue","(Ljava/util/Queue;Ljava/lang/Object;)Z",false));
            ClassWriter writer = new ClassWriter(0);
            type.accept(writer);
            return writer.toByteArray();
        }
        return null;
    }
}
