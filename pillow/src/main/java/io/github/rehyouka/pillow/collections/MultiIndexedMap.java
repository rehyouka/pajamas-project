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


import org.apache.commons.lang3.tuple.Pair;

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
public class MultiIndexedMap<FstIdx, SecIdx, Value> implements PillowCollection {
    private final Map<FstIdx, Value> fstMap;
    private final Map<SecIdx, Value> secMap;
    private final Function<Value, FstIdx> fstIdxExtractor;
    private final Function<Value, SecIdx> secIdxExtractor;

    public MultiIndexedMap(@Nonnull Function<Value, FstIdx> fstIdxExtractor,
                           @Nonnull Function<Value, SecIdx> secIdxExtractor) {
        this.fstMap = new HashMap<>();
        this.secMap = new HashMap<>();
        this.fstIdxExtractor = Objects.requireNonNull(fstIdxExtractor);
        this.secIdxExtractor = Objects.requireNonNull(secIdxExtractor);
    }

    @Nonnull
    public Pair<FstIdx, SecIdx> put(@Nullable Value value) {
        FstIdx fstIdx = this.fstIdxExtractor.apply(value);
        SecIdx secIdx = this.secIdxExtractor.apply(value);
        this.fstMap.put(fstIdx, value);
        this.secMap.put(secIdx, value);
        return Pair.of(fstIdx, secIdx);
    }

    @Nullable
    public Value getByFstIdx(@Nullable FstIdx fstIdx) {
        return this.fstMap.get(fstIdx);
    }

    @Nullable
    public Value getBySecIdx(@Nullable SecIdx secIdx) {
        return this.secMap.get(secIdx);
    }

    public boolean containsFstIdx(@Nullable FstIdx fstIdx) {
        return this.fstMap.containsKey(fstIdx);
    }

    public boolean containsSecIdx(@Nullable SecIdx secIdx) {
        return this.secMap.containsKey(secIdx);
    }

    @Override
    public int size() {
        return this.fstMap.size();
    }

    @Override
    public boolean isEmpty() {
        return this.fstMap.isEmpty();
    }

    @Override
    public void clear() {
        this.fstMap.clear();
        this.secMap.clear();
    }
}
