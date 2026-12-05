package eu.javaspecialists.tjsn.issue339;

import jdk.management.VirtualThreadSchedulerMXBean;

import java.io.IOException;
import java.lang.management.ManagementFactory;

public class CarrierThreadMuncher {
    private static class WelcomeScript {
        static {
            var hello = Thread.startVirtualThread(() ->
                    System.out.println("Hello world"));
            try {
                hello.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String... args)
            throws Exception {
        new CarrierThreadMuncher().run();
    }

    public final void run() throws Exception {
        createOneClassPerCarrierThread();

        Thread.sleep(1000);
        var cool = Thread.startVirtualThread(() ->
                System.out.println("This is so cool!!!"));
        cool.join();
    }

    private void createOneClassPerCarrierThread()
            throws IOException {
        var bytes = getWelcomeScriptClassBytes();
        var carrierParallelism = getCarrierParallelism();
        for (var i = 0; i < carrierParallelism; i++) {
            Thread.ofPlatform()
                    .daemon()
                    .name("initializer-" + i)
                    .start(() -> createJammedClass(bytes));
        }
    }

    private static byte[] getWelcomeScriptClassBytes()
            throws IOException {
        var filename = WelcomeScript.class.getName()
                .replace('.', '/') + ".class";
        try (var in = WelcomeScript.class
                .getResourceAsStream("/" + filename)) {
            return in.readAllBytes();
        }
    }

    // https://www.javaspecialists.eu/archive/Issue338.html
    private static int getCarrierParallelism() {
        return ManagementFactory.getPlatformMXBean(
                        VirtualThreadSchedulerMXBean.class)
                .getParallelism();
    }

    protected void createJammedClass(byte[] bytes) {
        try {
            var loader = new ClassLoader() {
                public Class<?> define(byte[] bytes) {
                    return defineClass(null, bytes,
                            0, bytes.length);
                }
            };
            var clazz = loader.define(bytes);
            Class.forName(
                    clazz.getName(), true, loader);
        } catch (ClassNotFoundException e) {
            throw new AssertionError(e);
        }
    }
}