/*
 * Copyright 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.rehyouka.pillow.collections;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

import io.github.rehyouka.pillow.api.PillowCollection;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/12/6
 */
public class IndexedMap<Index, Value> implements PillowCollection {
    private final Map<Index, Value> map;
    private final Function<Value, Index> indexExtractor;

    public IndexedMap(@Nonnull Function<Value, Index> indexExtractor) {
        this.map = new HashMap<>();
        this.indexExtractor = Objects.requireNonNull(indexExtractor);
    }

    @Nullable
    public Index put(@Nullable Value value) {
        Index index = this.indexExtractor.apply(Objects.requireNonNull(value));
        this.map.put(index, value);
        return index;
    }

    @Nullable
    public Value get(@Nullable Index index) {
        return this.map.get(index);
    }

    @Nullable
    public Index indexOf(@Nullable Value value) {
        for (Map.Entry<Index, Value> entry : this.map.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public boolean contains(@Nullable Index index) {
        return this.map.containsKey(index);
    }

    @Override
    public int size() {
        return this.map.size();
    }

    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    @Override
    public void clear() {
        this.map.clear();
    }
}
