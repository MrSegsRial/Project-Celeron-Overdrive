package dev.mrsegsrial.overdrive.core;

import java.lang.invoke.*;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;

/** Exercise the user's actual AE2 method against isolated test doubles, without GL or a game. */
public class CableTest extends ClassLoader {
    public enum Face { DOWN, UP, NORTH, SOUTH, WEST, EAST }
    public interface Part {
        boolean requireDynamicRender();
        void renderDynamic(double x,double y,double z,float partial,int stage);
    }
    public static class Base {}
    public static class Bus extends Base implements Part {
        int side, present, dynamic;
        long visits, draws;
        public Part getPart(Face face) {
            side=face.ordinal();
            visits=visits*7+side+1;
            return (present & 1<<side)!=0 ? this : null;
        }
        public boolean requireDynamicRender() { return (dynamic & 1<<side)!=0; }
        public void renderDynamic(double x,double y,double z,float partial,int stage) {
            if(x!=1 || y!=2 || z!=-3 || partial!=0.25f || stage!=4) throw new AssertionError();
            draws=draws*7+side+1;
        }
    }

    MethodHandle load(byte[] data) throws Throwable {
        Map<String,String> aliases=new HashMap<>();
        aliases.put("net/minecraft/client/renderer/tileentity/TileEntitySpecialRenderer","java/lang/Object");
        aliases.put("net/minecraft/tileentity/TileEntity","java/lang/Object");
        aliases.put("net/minecraft/util/EnumFacing",Type.getInternalName(Face.class));
        aliases.put("appeng/api/parts/IPart",Type.getInternalName(Part.class));
        aliases.put("appeng/tile/AEBaseTile",Type.getInternalName(Base.class));
        aliases.put("appeng/tile/networking/TileCableBusTESR",Type.getInternalName(Bus.class));
        ClassWriter w=new ClassWriter(0);
        new ClassReader(data).accept(new ClassRemapper(w,new SimpleRemapper(aliases)),0);
        byte[] code=w.toByteArray();
        Class<?> renderer=defineClass(null,code,0,code.length);
        return MethodHandles.lookup().findVirtual(renderer,"render",MethodType.methodType(void.class,
                Base.class,double.class,double.class,double.class,float.class,int.class,float.class))
                .bindTo(renderer.newInstance());
    }

    static void render(MethodHandle handle, Base tile) throws Throwable {
        handle.invokeExact(tile,1d,2d,-3d,.25f,4,1f);
    }

    public static void main(String[] args) throws Throwable {
        byte[] bytes=Files.readAllBytes(Paths.get(args[0]));
        Properties p=new Properties();
        p.setProperty("profile","BALANCED");
        PatchRegistry registry=new PatchRegistry(new Settings(p));
        EnumReads.ae2(registry);
        byte[] changed=registry.transform("appeng.tile.networking.CableBusTESR",bytes);
        if (changed==bytes) throw new AssertionError("fingerprint mismatch");
        MethodHandle[] methods={new CableTest().load(bytes),new CableTest().load(changed)};
        Bus b=new Bus();
        for (MethodHandle method:methods) {
            render(method,new Base());
            render(method,null);
            for(int mask=0;mask<4096;mask++) {
                b.present=mask&63;
                b.dynamic=mask>>6;
                b.visits=b.draws=0;
                render(method,b);
                long expected=0;
                for(int i=0;i<6;i++) if ((b.present & b.dynamic & 1<<i)!=0) expected=expected*7+i+1;
                if(b.visits!=Integer.parseInt("123456",7) || b.draws!=expected) throw new AssertionError(mask);
            }
        }
        com.sun.management.ThreadMXBean bean=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
        long id=Thread.currentThread().getId();
        System.out.print("{\"masksPerVariant\":4096,\"callsPerBatch\":200000,\"allocatedBytesOriginalThenPatched\":[");
        for(int n=0;n<10;n++) {
            long start=bean.getThreadAllocatedBytes(id);
            for(int k=0;k<200000;k++) render(methods[n%2],b);
            long delta=bean.getThreadAllocatedBytes(id)-start;
            if(n>=2) System.out.print((n==2?"":",")+delta);
        }
        System.out.println("]}");
    }
}
