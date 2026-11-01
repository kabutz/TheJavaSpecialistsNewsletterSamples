package eu.javaspecialists.tjsn.issue338;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.Executors.newSingleThreadScheduledExecutor;

/**
 * In Java 21, blocking file I/O in java.io (e.g.
 * FileInputStream.read()) was wrapped in
 * jdk.internal.misc.Blocker.begin()/end(). On a virtual
 * thread, this could increase the number of carrier threads
 * to keep the parallelism high. Since Java 23, this
 * compensation was removed from java.io. With only one
 * carrier thread, a virtual thread stuck in a file read now
 * freezes all the other virtual threads, potentially
 * getting our JVM kicked out of clusters for being
 * unresponsive.
 * <p>
 * To make "slow file" deterministic, we read from a named
 * pipe (FIFO), which blocks in the read() system call until
 * a writer sends data. A file on a slow NFS share or a
 * stalled disk behaves the same way.
 * <p>
 * <p>
 * Run with -XX:ActiveProcessors=1 to simulate a single core
 * machine
 * Run with Java 21/22: the ticker keeps ticking whilst the
 * reader is blocked.
 * Run with Java 23+: the ticker stops until the read
 * completes.
 * Only works on Unix-like systems (needs mkfifo).
 */
public class VirtualThreadFileBlockingDemo {
    private static final long BLOCK_MS = 3000;
    private static final long TICKER_PERIOD = 250;

    public static void main(String... args)
            throws Exception {
        if (Runtime.getRuntime().availableProcessors() != 1) {
            System.err.println("Please use JVM flag " +
                    "-XX:ActiveProcessorCount=1");
            System.exit(1);
        }

        System.out.printf("Java Version: %s, cores: %d%n",
                Runtime.getRuntime().version(),
                Runtime.getRuntime().availableProcessors());

        var dir = Files.createTempDirectory("vtfifo");
        var fifo = dir.resolve("slowfile");
        new ProcessBuilder("mkfifo", fifo.toString())
                .inheritIO().start().waitFor();
        try {
            run(fifo);
        } finally {
            Files.deleteIfExists(fifo);
            Files.deleteIfExists(dir);
        }
    }

    private static void run(Path fifo) throws Exception {
        var start = System.nanoTime();
        var readerBlocked = new AtomicBoolean(false);
        var ticksWhileBlocked = new AtomicInteger();
        try (var ticker = newSingleThreadScheduledExecutor(
                Thread.ofVirtual().name("ticker").factory())
        ) {
            ticker.scheduleAtFixedRate(() -> {
                System.out.printf("%5dms tick on %s%n",
                        ms(start), Thread.currentThread());
                if (readerBlocked.get())
                    ticksWhileBlocked.incrementAndGet();
            }, 0, TICKER_PERIOD, TimeUnit.MILLISECONDS);

            Thread.sleep(600); // let the ticker get going

            var reader = Thread.startVirtualThread(() -> {
                System.out.printf("%5dms reader opening " +
                        "slow file%n", ms(start));
                readerBlocked.set(true);
                try (var in = new FileInputStream(
                        fifo.toFile())) {
                    var buf = new byte[8192];
                    // carrier thread is stuck here
                    var n = in.read(buf);
                    readerBlocked.set(false);
                    System.out.printf(
                            "%5dms reader got %d bytes%n",
                            ms(start), n);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });

            // A platform thread acts as the slow "disk",
            // supplying data later
            Thread.ofPlatform().name("slow-disk").start(() -> {
                try (var out = new FileOutputStream(
                        fifo.toFile())) {
                    Thread.sleep(BLOCK_MS);
                    out.write(new byte[1024]);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

            reader.join();
            Thread.sleep(600);
        }

        var expected = BLOCK_MS / TICKER_PERIOD;
        System.out.printf(
                "Ticks whilst reader was blocked: %d " +
                        "(expected ~%d)%n",
                ticksWhileBlocked.get(), expected);
        System.out.println(
                ticksWhileBlocked.get() >= expected / 2
                ? "OK: carrier was compensated, other " +
                        "virtual threads kept running"
                : "STARVED: the single carrier was stuck " +
                        "in file I/O");
    }

    private static long ms(long start) {
        return TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - start);
    }
}
