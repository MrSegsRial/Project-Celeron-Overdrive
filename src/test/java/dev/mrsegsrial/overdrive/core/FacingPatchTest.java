package dev.mrsegsrial.overdrive.core;

import com.google.common.io.ByteStreams;
import java.io.*;
import java.lang.reflect.Method;
import java.util.*;
import org.junit.Test;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import static org.junit.Assert.*;
import static dev.mrsegsrial.overdrive.core.PatchRegistry.State.*;

public class FacingPatchTest {
    private static final String NAME = "net.minecraft.util.EnumFacing";

    private static byte[] original(String name) throws IOException {
        try (InputStream in = FacingPatchTest.class.getResourceAsStream("/" + name.replace('.', '/') + ".class")) {
            return ByteStreams.toByteArray(in);
        }
    }

    private static PatchRegistry registry(String profile, String disabled) {
        Properties p = new Properties();
        p.setProperty("profile", profile);
        p.setProperty("patch." + disabled, "false");
        PatchRegistry r = new PatchRegistry(new Settings(p));
        FacingPatch.register(r);
        return r;
    }

    private static Class<?> load(byte[] bytes) throws Exception {
        return new ClassLoader(FacingPatchTest.class.getClassLoader()) {
            @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (!name.startsWith(NAME)) return super.loadClass(name, resolve);
                Class<?> type = findLoadedClass(name);
                if (type != null) return type;
                try {
                    byte[] data = name.equals(NAME) ? bytes : original(name);
                    return defineClass(name, data, 0, data.length);
                } catch (IOException e) { throw new ClassNotFoundException(name, e); }
            }
        }.loadClass(NAME);
    }

    @Test public void compareActualVanillaImplementations() throws Exception {
        byte[] input = original(NAME);
        PatchRegistry r = registry("BALANCED", "");
        byte[] result = r.transform(NAME, input);
        for (PatchRegistry.Entry entry : r.snapshot()) assertEquals(entry.reason, APPLIED, entry.state);
        Class<?> a = load(input), b = load(result);
        Method randomA = a.getMethod("func_176741_a", Random.class);
        Method randomB = b.getMethod("func_176741_a", Random.class);
        Random left = new Random(124), right = new Random(124);
        for (int i = 0; i < 10000; i++)
            assertEquals(randomA.invoke(null, left).toString(), randomB.invoke(null, right).toString());
        assertEquals(left.nextLong(), right.nextLong());
        Method vectorA = a.getMethod("func_176737_a", float.class, float.class, float.class);
        Method vectorB = b.getMethod("func_176737_a", float.class, float.class, float.class);
        float[] edge = {0f,-0f,1,-1,Float.MIN_VALUE,Float.MAX_VALUE,Float.NaN,
                        Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY};
        for (float x : edge) for (float y : edge) for (float z : edge)
            assertEquals(vectorA.invoke(null,x,y,z).toString(), vectorB.invoke(null,x,y,z).toString());
        for (int i = 0; i < 10000; i++) {
            float x = left.nextFloat() - .5f, y = left.nextFloat() - .5f, z = left.nextFloat() - .5f;
            assertEquals(vectorA.invoke(null,x,y,z).toString(), vectorB.invoke(null,x,y,z).toString());
        }
        Object[] exposed = (Object[]) b.getMethod("values").invoke(null);
        exposed[0] = null;
        assertNotNull(((Object[]) b.getMethod("values").invoke(null))[0]);
    }

    @Test public void profilesAndPerPatchOverride() throws Exception {
        byte[] bytes = original(NAME);
        for (String profile : Arrays.asList("SAFE","unknown","BALANCED","OVERDRIVE","WAAAAAGH")) {
            PatchRegistry r = registry(profile, "void.facing_random");
            r.transform(NAME, bytes);
            assertEquals(DISABLED, r.snapshot().get(0).state);
            assertEquals(profile.equals("SAFE") || profile.equals("unknown") ? DISABLED : APPLIED, r.snapshot().get(1).state);
        }
    }

    @Test public void overlapSkipsOnlyChangedMethod() throws Exception {
        ClassNode type = new ClassNode();
        new ClassReader(original(NAME)).accept(type, 0);
        for (MethodNode m : type.methods)
            if (m.name.equals("func_176741_a")) m.instructions.insert(new InsnNode(Opcodes.NOP));
        ClassWriter out = new ClassWriter(0);
        type.accept(out);
        PatchRegistry r = registry("BALANCED", "");
        r.transform(NAME, out.toByteArray());
        assertEquals(SKIPPED, r.snapshot().get(0).state);
        assertEquals(APPLIED, r.snapshot().get(1).state);
    }

    @Test public void malformedOrMissingTargetsRetainInput() {
        PatchRegistry r = registry("SAFE", "");
        byte[] invalid = {1};
        assertNull(r.transform(NAME, null));
        assertSame(invalid, r.transform("other", invalid));
        assertEquals(SKIPPED, r.snapshot().get(0).state);
        assertSame(invalid, r.transform(NAME, invalid));
        assertEquals(FAILED, r.snapshot().get(0).state);
        assertThrows(IllegalArgumentException.class, () -> FacingPatch.register(r));
    }
}
