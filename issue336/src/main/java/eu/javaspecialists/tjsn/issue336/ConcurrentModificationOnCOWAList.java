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

import java.util.Collections;
import java.util.concurrent.CopyOnWriteArrayList;

public class ConcurrentModificationOnCOWAList {
    void main() {
        var list = new CopyOnWriteArrayList<Integer>();
        Collections.addAll(list, 3, 1, 4, 1, 5, 9);
        var subList = list.subList(1, 4);
        System.out.println("subList = " + subList); // OK
        subList.add(1, 99);
        System.out.println("subList = " + subList); // OK
        list.add(1, 42);
        System.out.println("list = " + list); // OK
        System.out.println("subList = " + subList); // BOOM
    }
}
