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
package eu.javaspecialists.tjsn.issue336;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Fork(value = 3)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
public class CopyOnWriteArrayListSubListBenchmark {
    @Param({"2", "10", "100", "1000"})
    private int size;
    private CopyOnWriteArrayList<Integer> cow;

    @Setup(Level.Trial)
    public void setup() {
        cow = new CopyOnWriteArrayList<>(
                IntStream.range(0, size)
                        .boxed().toList());
    }

    /**
     * Create a subList(), then wrap that in an ArrayList.
     * Can cause {@link ConcurrentModificationException}
     * if outer COWAL is modified whilst we are using the
     * sublist. O(n) cost to the size of the sublist.
     */
    @Benchmark
    public int _0_subListThenWrapInArrayList(Blackhole bh) {
        return process(bh, new ArrayList<>(cow.subList(0, 2)));
    }

    /**
     * Wrap in an ArrayList, then create a subList(). Won't
     * cause {@link ConcurrentModificationException} if the
     * outer COWAL is modified. O(n) cost to the size of
     * the original list.
     */
    @Benchmark
    public int _1_wrapInArrayListThenSubList(Blackhole bh) {
        return process(bh, new ArrayList<>(cow).subList(0, 2));
    }

    /**
     * Wrap with List.copyOf(), then create a subList().
     * O(n) cost to the size of the original list in the
     * original implementation of List.copyOf(); O(1) cost
     * in our proposed change.
     */
    @Benchmark
    public int _2_wrapInListCopyOfThenSubList(Blackhole bh) {
        return process(bh, List.copyOf(cow).subList(0, 2));
    }

    /**
     * Wrap in a CopyOnWriteArrayList, then create a
     * subList(). The new COWAL will share the same array
     * as the original COWAL. Won't cause {@link
     * ConcurrentModificationException} if the original
     * COWAL is modified. O(1) cost to the size of the
     * original list. Access cost of the array field is
     * affected by the volatile modifier.
     */
    @Benchmark
    public int _3_wrapInCOWArrayListThenSubList(Blackhole bh) {
        return process(bh, new CopyOnWriteArrayList<>(cow).subList(0, 2));
    }

    /**
     * Clone the original list, then create a subList().
     * The new COWAL will share the same array
     * as the original COWAL. Won't cause {@link
     * ConcurrentModificationException} if the original
     * COWAL is modified. O(1) cost to the size of the
     * original list. However, slow due to cost of dynamic
     * reflection.
     */
    @Benchmark
    public int _4_cloneThenSubList(Blackhole bh) {
        return process(bh, ((List<Integer>) cow.clone()).subList(0, 2));
    }

    /**
     * The proposed snapshot() method, which creates an
     * immutable snapshot of the original
     * CopyOnWriteArrayList, sharing the same underlying
     * array. Since the reference to the array is no longer
     * volatile, access is potentially faster. O(1) cost to
     * the size of the original list.
     @Benchmark
     public int _5_snapshotThenSubList(Blackhole bh) {
     return process(bh, cow.snapshot().subList(0, 2));
     }
     */

    private int process(Blackhole bh, List<Integer> subList) {
        bh.consume(subList);
        return subList.get(0) + subList.get(1);
    }
}