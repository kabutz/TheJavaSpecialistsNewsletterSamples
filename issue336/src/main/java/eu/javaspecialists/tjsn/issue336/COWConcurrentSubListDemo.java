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
package eu.javaspecialists.tjsn.issue336;// subList()
// https://github.com/jobrunr/jobrunr/issues/1052

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.IntStream;

// from a consulting gig with JobRunr
public class COWConcurrentSubListDemo {
    public static void main(String... args) {
        var list = new CopyOnWriteArrayList<>(
                IntStream.range(0, 100)
                        .mapToObj("item-%d"::formatted)
                        .toList());

        Thread.ofPlatform().daemon().start(() -> {
            while (true) {
                list.add("a");
                list.remove("a");
            }
        });

        Thread.ofPlatform().daemon().start(() -> {
            while (true) {
                list.add("b");
                list.remove("b");
            }
        });

        var time = System.nanoTime();
        try {
            for (int i = 0; i < 100_000_000; i++) {
                // new eu.javaspecialists.tjsn.issue336.ImmutableSubList<>(list, 0, 2); // works 600ms
                // new ArrayList<>(list).subList(0, 2); // works 4.2s
                new ArrayList<>(list.subList(0, 2)); // causes ConcurrentModificationException
            }
        } finally {
            time = System.nanoTime() - time;
            System.out.printf("time = %dms%n", (time / 1_000_000));
        }
    }
}
