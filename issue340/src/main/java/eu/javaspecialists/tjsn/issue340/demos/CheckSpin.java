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

package eu.javaspecialists.tjsn.issue340.demos;

/**
 * Experiment to measure how long it takes to spin by
 * incrementing a volatile field, which is how the
 * LostNotifyDemo creates short delays. Each line of output
 * is the time for 100 million increments.
 */
public class CheckSpin {
    /**
     * Warms up the spin() method, then times it 100 times.
     */
    static void main() {
        // warmup
        for (int i = 0; i < 100; i++) {
            test();
        }

        testLonger();

        for (int i = 0; i < 100; i++) {
            var time = System.nanoTime();
            try {
                testLonger();
            } finally {
                time = System.nanoTime() - time;
                System.out.printf("time = %dms%n", (time / 1_000_000));
            }
        }
    }

    private static void test() {
        spin(10_000);
    }

    private static void testLonger() {
        spin(100_000_000L);
    }

    /**
     * Volatile so that the loop in {@link #spin(long)} does
     * not get optimized away.
     */
    private static volatile long spinner;

    /**
     * Increments a volatile field n times.
     *
     * @param n number of increments, at most
     *          Integer.MAX_VALUE, since the loop counter is
     *          an int
     */
    static void spin(long n) {
        for (int i = 0; i < n; i++) spinner++;
    }
}
