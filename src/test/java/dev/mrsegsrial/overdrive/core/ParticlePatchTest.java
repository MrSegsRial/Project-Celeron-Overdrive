package dev.mrsegsrial.overdrive.core;

import java.util.Properties;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;
import static org.objectweb.asm.Opcodes.*;

public class ParticlePatchTest {
    @Test public void requiresExplicitOptInEvenWithOldConfig() {
        Properties p = new Properties();
        ParticlePatch patch = new ParticlePatch();
        for (Settings.Profile profile: Settings.Profile.values()) {
            p.setProperty("profile", profile.name());
            assertFalse(new Settings(p).permits(patch));
            p.setProperty("patch."+patch.id,"true");
            assertEquals(profile.ordinal()>=Settings.Profile.OVERDRIVE.ordinal(),new Settings(p).permits(patch));
            p.remove("patch."+patch.id);
        }
    }

    @Test public void onlyAcceptForgeQueueAndRejectDoublePatch() throws Exception {
        ParticlePatch patch=new ParticlePatch();
        byte[] vanilla=EnumReadsTest.read(patch.target);
        assertNull(patch.verifiedTransform(vanilla));
        ClassNode cls=new ClassNode();
        new ClassReader(vanilla).accept(cls,0);
        MethodNode m=cls.methods.stream().filter(v->(v.name+v.desc).equals(patch.method)).findFirst().get();
        InsnList guard=new InsnList();
        LabelNode proceed=new LabelNode();
        guard.add(new VarInsnNode(ALOAD,1));
        guard.add(new JumpInsnNode(IFNONNULL,proceed));
        guard.add(new InsnNode(RETURN));
        guard.add(proceed);
        guard.add(new FrameNode(F_SAME,0,null,0,null));
        m.instructions.insert(guard);
        ClassWriter w=new ClassWriter(0);
        cls.accept(w);
        byte[] changed=patch.verifiedTransform(w.toByteArray());
        assertNotNull(changed);
        assertNull(patch.verifiedTransform(changed));
        m.instructions.insert(new InsnNode(NOP));
        w=new ClassWriter(0);
        cls.accept(w);
        assertNull(patch.verifiedTransform(w.toByteArray()));
    }
}
