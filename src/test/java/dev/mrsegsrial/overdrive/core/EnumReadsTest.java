package dev.mrsegsrial.overdrive.core;

import com.google.common.io.ByteStreams;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.*;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;
import static dev.mrsegsrial.overdrive.core.PatchRegistry.State.*;

public class EnumReadsTest {
    public enum Direction { SOUTH, DOWN, WEST, UP, NORTH, EAST }
    public static class Loop {
        public static int lookup(int limit) {
            int v = 3;
            for (Direction d : Direction.values()) {
                if (d.ordinal() == limit) break;
                v = 37*v + d.ordinal();
            }
            return v;
        }
    }

    static byte[] read(String name) throws Exception {
        try (InputStream in=EnumReadsTest.class.getResourceAsStream("/"+name.replace('.','/')+".class")) {
            return ByteStreams.toByteArray(in);
        }
    }

    private PatchRegistry create(String profile, String veto) {
        Properties p = new Properties();
        p.setProperty("profile",profile);
        p.setProperty("patch."+veto,"false");
        PatchRegistry r = new PatchRegistry(new Settings(p));
        EnumReads.register(r);
        EnumReads.mekanism(r);
        EnumReads.ae2(r);
        return r;
    }

    @Test public void privateSnapshotPreservesOrderEarlyExitAndPublicDefensiveCopies() throws Exception {
        byte[] original = read(Loop.class.getName());
        ClassNode type = new ClassNode();
        new ClassReader(original).accept(type,ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);
        MethodNode loop = type.methods.stream().filter(m->m.name.equals("lookup")).findFirst().get();
        EnumReads patch = new EnumReads("test.loop",PatchRegistry.Engine.VOID,Settings.Profile.SAFE,
                Loop.class.getName(),"lookup(I)I",Type.getInternalName(Direction.class),EnumReads.hash(loop));
        byte[] changed = patch.verifiedTransform(original);
        assertNotNull(changed);
        Class<?> transformed = new ClassLoader(getClass().getClassLoader()) {
            Class<?> load() { return defineClass(Loop.class.getName(),changed,0,changed.length); }
        }.load();
        Method method = transformed.getMethod("lookup",int.class);
        for (int n=-1;n<10;n++) {
            Direction.values()[0] = null;
            assertEquals(Loop.lookup(n),method.invoke(null,n));
        }
        assertNull(patch.verifiedTransform(changed));
        loop.instructions.insert(new InsnNode(Opcodes.NOP));
        ClassWriter writer = new ClassWriter(0);
        type.accept(writer);
        assertNull(patch.verifiedTransform(writer.toByteArray()));
    }

    @Test public void rejectUnpatchedVanillaInsteadOfGuessingForgeShape() throws Exception {
        PatchRegistry r = create("OVERDRIVE","");
        for (String name : Arrays.asList("net.minecraft.world.World","net.minecraft.entity.EntityLivingBase")) {
            byte[] original = read(name);
            assertSame(original,r.transform(name,original));
        }
        for (PatchRegistry.Entry e:r.snapshot()) assertEquals(SKIPPED,e.state);
    }

    @Test public void everyNewPatchHasAnIndependentVeto() {
        for (PatchRegistry.Entry veto:create("OVERDRIVE","").snapshot()) {
            for (PatchRegistry.Entry e:create("OVERDRIVE",veto.id).snapshot())
                assertEquals(e.id.equals(veto.id) ? DISABLED : SKIPPED,e.state);
        }
    }

    @Test public void rendererOnlyChangesEnumReadAndLeavesBoundsCodeIntact() throws Exception {
        String name = "net.minecraft.client.renderer.BlockModelRenderer";
        byte[] in = read(name);
        assertSame(in,create("OVERDRIVE","").transform(name,in));
        // Forge retains the synthetic switch field name at runtime. SpecialSource maps it.
        ClassNode source = new ClassNode();
        new ClassReader(in).accept(source,0);
        for (MethodNode method : source.methods) for (AbstractInsnNode op : method.instructions.toArray()) {
            if (op instanceof FieldInsnNode && "field_178290_a".equals(((FieldInsnNode)op).name))
                ((FieldInsnNode)op).name = "$SwitchMap$net$minecraft$util$EnumFacing";
        }
        ClassWriter writer = new ClassWriter(0);
        source.accept(writer);
        in = writer.toByteArray();
        assertSame(in,create("BALANCED","").transform(name,in));
        byte[] out = create("OVERDRIVE","").transform(name,in);
        assertNotSame(in,out);
        ClassNode n = new ClassNode();
        new ClassReader(out).accept(n,0);
        MethodNode m = n.methods.stream().filter(t->t.name.equals("func_187494_a")).findFirst().get();
        int reads = 0;
        for (AbstractInsnNode op:m.instructions.toArray()) {
            if (op instanceof FieldInsnNode && ((FieldInsnNode)op).name.startsWith("co$")) {
                reads++;
                assertEquals(Opcodes.GETSTATIC,op.getOpcode());
                assertEquals(Opcodes.ARRAYLENGTH,op.getNext().getOpcode());
            }
        }
        assertEquals(1,reads);
    }
}
