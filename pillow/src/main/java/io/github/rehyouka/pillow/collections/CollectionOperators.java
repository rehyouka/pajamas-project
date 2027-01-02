/*
 * Copyright 2027 the original author or authors.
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

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author Lord GPT
 * @since 2026/12/30
 */
public final class CollectionOperators {

    private CollectionOperators() {
        throw new AssertionError("No instances");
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
