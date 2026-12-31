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

package eu.javaspecialists.tjsn.issue340.busywait;

import eu.javaspecialists.tjsn.issue340.busywait.WaitCondition;

public class BusyWaiter {
    private BusyWaiter() {}

    public static boolean waitFor(WaitCondition condition,
                                  long millis) {
        long deadline = System.currentTimeMillis() + millis;
        for (int i = 0; condition.ready(); i++) {
            if ((i & 1023) == 1023) {
                if (System.currentTimeMillis() > deadline)
                    return false;
                Thread.yield();
            }
        }
        return true;
    }

    public static void waitFor(WaitCondition condition) {
        for (int i = 0; condition.ready(); i++) {
            if ((i & 1023) == 1023) Thread.yield();
        }
    }
}