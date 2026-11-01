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

import java.util.AbstractList;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class ImmutableSubList<E> extends AbstractList<E> {
    private final Object[] elements;

    public ImmutableSubList(CopyOnWriteArrayList<E> list,
                            int fromIndex, int toIndex) {
        Objects.requireNonNull(list, "list");
        if (fromIndex < 0 || fromIndex > toIndex)
            throw new IndexOutOfBoundsException();
        this.elements = new Object[toIndex - fromIndex];
        var index = 0;
        for (var iterator = list.listIterator(fromIndex);
             iterator.hasNext() &&
                     index + fromIndex < toIndex; ) {
            var next =  iterator.next();
            elements[index++] = next;
        }
        if (index < elements.length)
            throw new IndexOutOfBoundsException();
    }

    @Override
    public E get(int index) {
        Objects.checkIndex(index, elements.length);
        @SuppressWarnings("unchecked")
        var element = (E) elements[index];
        return element;
    }

    @Override
    public int size() {
        return elements.length;
    }
}
