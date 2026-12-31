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

package eu.javaspecialists.tjsn.issue340.counterbalance;

import eu.javaspecialists.tjsn.issue340.latch.Latch;

/**
 * We want the notify() and interrupt() to have an effect at
 * roughly the same time. The CounterBalance adds spin
 * delays until we have a roughly 50/50 chance of either a
 * notify() or an interrupt().
 */
public class CounterBalance {
    private int center = 0;
    private final ReadyToGo notifier, interrupter;

    public CounterBalance(ReadyToGo notifier,
                          ReadyToGo interrupter) {
        this.notifier = notifier;
        this.interrupter = interrupter;
    }

    public void readyNotifierAndInterrupter(Latch latch,
                                            long round) {
        int delay = center;
        if (delay < 0) {
            notifier.ready(latch, round);
            spin(-delay); // delay interrupter
            interrupter.ready(latch, round);
        } else {
            interrupter.ready(latch, round);
            spin(delay); // delay notifier
            notifier.ready(latch, round);
        }
    }

    public void notifyWon() {
        center += 4;
    }

    public void interruptWon() {
        center -= 4;
    }

    private static volatile long spinner;

    private static void spin(int n) {
        // Prevent HotSpot optimizing this away by making
        // the spinner field volatile
        for (int i = 0; i < n; i++) spinner++;
    }
}