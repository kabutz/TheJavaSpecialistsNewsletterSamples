package eu.javaspecialists.tjsn.issue338;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.management.ManagementFactory;
import java.lang.management.PlatformManagedObject;

public class SaferVirtualThreadFileBlockingDemo {
    public static void main(String... args)
            throws Exception {
        setParallelismToAtLeast2();
        VirtualThreadFileBlockingDemo.main(args);
    }

    private static void setParallelismToAtLeast2()
            throws ReflectiveOperationException {
        try {
            // Using reflection so that it compiles and runs
            // in pre Java 24 versions
            var mxBeanIntf = Class.forName(
                            "jdk.management." +
                                    "VirtualThreadSchedulerMXBean")
                    .asSubclass(PlatformManagedObject.class);
            var vt = ManagementFactory.getPlatformMXBean(mxBeanIntf);
            var getParallelism = MethodHandles.lookup().findVirtual(
                    mxBeanIntf, "getParallelism",
                    MethodType.methodType(int.class)
            );
            var setParallelism = MethodHandles.lookup().findVirtual(
                    mxBeanIntf, "setParallelismToAtLeast2",
                    MethodType.methodType(void.class, int.class)
            );
            try {
                if ((int) getParallelism.invoke(vt) == 1) {
                    setParallelism.invoke(vt, 2);
                }
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable e) {
                throw new AssertionError(e);
            }
        } catch (ClassNotFoundException ignore) {
        }
    }
}