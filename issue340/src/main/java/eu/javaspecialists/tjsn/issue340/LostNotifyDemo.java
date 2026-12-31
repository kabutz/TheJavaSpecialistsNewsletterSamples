/*
 * Copyright 2000-2026 Heinz Max Kabutz
 * All rights reserved.
 *
 * From The Java Specialists' Newsletter (https://www.javaspecialists.eu)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.javaspecialists.tjsn.issue340;

import eu.javaspecialists.tjsn.issue340.busywait.BusyWaiter;
import eu.javaspecialists.tjsn.issue340.busywait.WaitCondition;
import eu.javaspecialists.tjsn.issue340.counterbalance.CounterBalance;
import eu.javaspecialists.tjsn.issue340.counterbalance.ReadyToGo;
import eu.javaspecialists.tjsn.issue340.latch.Latch;
import eu.javaspecialists.tjsn.issue340.latch.LatchFactory;
import eu.javaspecialists.tjsn.issue340.latch.LatchSynchronized;

public class LostNotifyDemo {
    public static void main(String[] args) {
        long total = args.length > 0 ?
                Long.parseLong(args[0]) : 10000000;
        LostNotifyDemo demo = new LostNotifyDemo(total,
                new LatchFactory() {
                    public Latch create() {
                        // return new LatchReentrantLock();
                        return new LatchSynchronized();
                    }
                });
        demo.startThreads();
        long lost = demo.run();
        System.exit(lost > 0 ? 1 : 0);
    }

    private final PrimaryWaitingWorker primaryWaiter =
            new PrimaryWaitingWorker();
    private final Worker secondaryWaiter =
            new SecondaryWaitingWorker();
    private final Worker notifier =
            new NotifyingWorker();
    private final Worker interrupter =
            new InterruptingWorker();
    private final StatusReporter reporter =
            new StatusReporter();
    private final long total;
    private final LatchFactory latchFactory;
    /**
     * Only accessed by main thread - no synchronization
     * necessary.
     */
    private long rounds = 0, notified = 0,
            interrupted = 0, lost = 0;

    public LostNotifyDemo(long total,
                          LatchFactory latchFactory) {
        this.total = total;
        this.latchFactory = latchFactory;
    }

    private void startThreads() {
        primaryWaiter.start();
        secondaryWaiter.start();
        notifier.start();
        interrupter.start();
    }

    private long run() {
        reporter.printStart();
        CounterBalance counterBalance = new CounterBalance(
                notifier, interrupter);

        for (long round = 1; round <= total; round++) {
            Latch latch = latchFactory.create();
            // W1 goes into the wait set ...
            primaryWaiter.ready(latch, round);
            if (!latch.waitForWaiters(1))
                reporter.stuckWaitingForW1Start(round);
            // ... then W2
            secondaryWaiter.ready(latch, round);
            if (!latch.waitForWaiters(2))
                reporter.stuckWaitingForW2Start(round);
            // ... then notify() and interrupt() together
            counterBalance.readyNotifierAndInterrupter(
                    latch, round);

            if (!primaryWaiter.waitFor(round, 10000))
                reporter.stuckWaitingForW1Finish(round);
            if (!notifier.waitFor(round, 10000))
                reporter.stuckWaitingForNotifierFinish(round);

            if (primaryWaiter.returnedNormally()) {
                notified++;    // W1 took the notification
                counterBalance.notifyWon();
                // wake up with a single notify
                latch.arrive();
                if (!secondaryWaiter.waitFor(round, 10000))
                    reporter.stuckWaitingForW2Finish(round);
            } else { // W1 exited with InterruptedException
                interrupted++; // so notification must go to W2
                counterBalance.interruptWon();
                if (!secondaryWaiter.waitFor(round, 1000)) {
                    lost++;
                    reporter.lostNotification(round);
                    // wake up with a single notify
                    latch.arrive();
                    if (!secondaryWaiter.waitFor(round, 10000))
                        reporter.stuckWaitingForW2Finish(round);
                }
            }

            rounds++;

            reporter.showProgress();
        }
        reporter.showResult();
        return lost;
    }

    private abstract class Worker extends Thread
            implements ReadyToGo {
        protected volatile long done;

        protected Worker() {
            // Thread names by subclass name
            setName(getSimpleClassName(getClass()) + "Thread");
            // Daemon worker threads simply die once the
            // main thread is done with the experiment.
            setDaemon(true);
        }

        public final void run() {
            // Keeps spinning whilst main thread is alive
            for (long round = 1; ; round++) {
                if (interrupted())
                    throw new AssertionError("Should not " +
                            "start threads interrupted");
                arriveAndAwaitAdvance(round);
                run(round);
                done = round;
            }
        }

        protected abstract void run(long round);

        public long done() {
            return done;
        }

        boolean waitFor(final long round, long millis) {
            return BusyWaiter.waitFor(new WaitCondition() {
                public boolean ready() {
                    return done < round;
                }
            }, millis);
        }

        protected volatile Latch latch;
        protected volatile long round;

        public void ready(Latch latch, long round) {
            this.latch = latch;
            this.round = round;
        }

        protected void arriveAndAwaitAdvance(
                final long round) {
            BusyWaiter.waitFor(new WaitCondition() {
                public boolean ready() {
                    return Worker.this.round < round;
                }
            });
        }
    }

    /**
     * W1, the thread that is first in the wait set and that
     * gets both the notify and the interrupt.
     */
    public class PrimaryWaitingWorker extends Worker {
        private volatile boolean returnedNormally;

        protected void run(long round) {
            returnedNormally = latch.await();
            while (interrupter.done() < round)
                arriveAndAwaitAdvance(round);
            // clear an interrupt that arrived after a
            // normal return
            Thread.interrupted();
        }

        public boolean returnedNormally() {
            return returnedNormally;
        }
    }

    /**
     * W2, the thread that is second in the wait set. It must
     * get the notification if W1 was interrupted.
     */
    public class SecondaryWaitingWorker extends Worker {
        protected void run(long round) {
            if (!latch.await()) throw new AssertionError();
        }
    }

    /**
     * Notifies one waiting thread.
     */
    public class NotifyingWorker extends Worker {
        protected void run(long round) {
            latch.arrive();
        }
    }

    /**
     * Interrupts W1 at roughly the same time as the
     * NotifyingWorker calls notify().
     */
    public class InterruptingWorker extends Worker {
        protected void run(long round) {
            primaryWaiter.interrupt();
        }
    }

    private class StatusReporter {
        private final String version = get("java.version");
        private final String vendor = get("java.vendor");
        private final String vmname = get("java.vm.name");
        private final String vmversion = get("java.vm.version");
        private final String osarch = get("os.arch");
        private final long start = System.currentTimeMillis();
        private long nextReport = start + 10000;

        private String get(String property) {
            return System.getProperty(property);
        }

        public void printStart() {
            System.out.println("java.version=" + version +
                    " java.vendor=" + vendor +
                    " java.vm.name=" + vmname +
                    " java.vm.version=" + vmversion +
                    " os.arch=" + osarch +
                    " target=" + total +
                    " latchClass=" + getSimpleClassName(
                    latchFactory.create()));
        }

        public void stuckWaitingForW1Start(long round) {
            stuck("W1 did not start waiting", round);
        }

        public void stuckWaitingForW2Start(long round) {
            stuck("W2 did not start waiting", round);
        }

        public void stuckWaitingForW1Finish(long round) {
            stuck("W1 did not finish", round);
        }

        public void stuckWaitingForW2Finish(long round) {
            stuck("W2 did not wake up after second arrive()",
                    round);
        }

        public void stuckWaitingForNotifierFinish(long round) {
            stuck("arrive() did not finish", round);
        }

        public void stuck(String why, long round) {
            // should never happen
            System.out.println("DEMO STUCK in round " +
                    round + ": " + why);
            System.exit(3);
        }

        public void lostNotification(long round) {
            System.out.println("LOST NOTIFICATION in " +
                    "round " + round + ": W1 threw " +
                    "InterruptedException, W2 still " +
                    "waiting 1s after notify()");
        }

        public void showProgress() {
            long now = System.currentTimeMillis();
            if (now >= nextReport) {
                nextReport = now + 10000;
                System.out.println((now - start) / 1000 +
                        " s:" +
                        " rounds=" + rounds + "/" + total +
                        " notified=" + notified +
                        " interrupted=" + interrupted +
                        " lost=" + lost);
            }
        }

        public void showResult() {
            long elapsed = Math.max(1,
                    System.currentTimeMillis() - start);
            System.out.println("RESULT" +
                    " java.vm.version=" + vmversion +
                    " rounds=" + rounds +
                    " notified=" + notified +
                    " interrupted=" + interrupted +
                    " lost=" + lost +
                    " seconds=" + elapsed / 1000 +
                    " roundsPerSecond=" + rounds * 1000 / elapsed
                    + (lost > 0 ?
                    "  <-- forbidden by JLS 17.2.4" : ""));
        }
    }

    private String getSimpleClassName(Object object) {
        Class clazz = object.getClass();
        return clazz.getName().replaceAll(".*\\.", "");
    }
}