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

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;


/**
 * @author Lord GPT
 * @since 2026/12/30
 */
public final class CollectionOperators {

    private CollectionOperators() {
        throw new AssertionError("No instances");
    }

    /**
     * Returns the intersection of two collections.
     *
     * <p>Elements are considered equal when their extracted keys are equal.
     * The result preserves the encounter order of c1 and contains the
     * first occurrence of each matching key.</p>
     */
    @Nonnull
    public static <T> Collection<T> intersect(@Nullable Collection<T> c1, @Nullable Collection<T> c2,
                                              @Nonnull Function<T, String> keyExtractor) {

        Objects.requireNonNull(keyExtractor, "keyExtractor");

        if (c1 == null || c1.isEmpty() || c2 == null || c2.isEmpty()) {
            return new ArrayList<>();
        }

        Set<String> keys = new HashSet<>();
        for (T element : c2) {
            keys.add(keyExtractor.apply(element));
        }

        Set<String> seen = new HashSet<>();
        List<T> result = new ArrayList<>();

        for (T element : c1) {
            String key = keyExtractor.apply(element);

            if (keys.contains(key) && seen.add(key)) {
                result.add(element);
            }
        }

        return result;
    }

    /**
     * Returns the union of two collections.
     *
     * <p>Elements are considered equal when their extracted keys are equal.
     * The result preserves the encounter order of c1 followed by c2.
     * The first occurrence of each key is retained.</p>
     */
    @Nonnull
    public static <T> Collection<T> union(@Nullable Collection<T> c1, @Nullable Collection<T> c2, @Nonnull Function<T
            , String> keyExtractor) {

        Objects.requireNonNull(keyExtractor, "keyExtractor");

        Map<String, T> result = new LinkedHashMap<>();

        if (c1 != null) {
            for (T element : c1) {
                result.putIfAbsent(keyExtractor.apply(element), element);
            }
        }

        if (c2 != null) {
            for (T element : c2) {
                result.putIfAbsent(keyExtractor.apply(element), element);
            }
        }

        return new ArrayList<>(result.values());
    }

    /**
     * Returns the difference of two collections (c1 - c2).
     *
     * <p>Elements are considered equal when their extracted keys are equal.
     * The result preserves the encounter order of c1 and contains the
     * first occurrence of each key not present in c2.</p>
     */
    @Nonnull
    public static <T> Collection<T> difference(@Nullable Collection<T> c1, @Nullable Collection<T> c2,
                                               @Nonnull Function<T, String> keyExtractor) {

        Objects.requireNonNull(keyExtractor, "keyExtractor");

        if (c1 == null || c1.isEmpty()) {
            return new ArrayList<>();
        }

        Set<String> excludedKeys = new HashSet<>();

        if (c2 != null) {
            for (T element : c2) {
                excludedKeys.add(keyExtractor.apply(element));
            }
        }

        Set<String> seen = new HashSet<>();
        List<T> result = new ArrayList<>();

        for (T element : c1) {
            String key = keyExtractor.apply(element);

            if (!excludedKeys.contains(key) && seen.add(key)) {
                result.add(element);
            }
        }

        return result;
    }

    public static <K, V> List<V> getMany(Map<K, V> aMap, Collection<K> keys) {
        return MapUtils.isNotEmpty(aMap) && CollectionUtils.isNotEmpty(keys)
                ? keys
                .stream()
                .distinct()
                .map(aMap::get)
                .toList()
                : Collections.emptyList();
    }
}
