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

package io.github.rehyouka.auth.utils;


import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author william
 * @since 2024/12/22
 */
public final class ObjectUtil {
    private ObjectUtil() {
    }

    public static <T> List<T> getOrEmpty(List<T> aList) {
        if (CollectionUtils.isEmpty(aList)) {
            return Collections.emptyList();
        }
        return aList;
    }

    public static <T> Set<T> getOrEmpty(Set<T> aSet) {
        if (CollectionUtils.isEmpty(aSet)) {
            return Collections.emptySet();
        }
        return aSet;
    }

    public static <K, V> Map<K, V> getOrEmpty(Map<K, V> aMap) {
        if (MapUtils.isEmpty(aMap)) {
            return Collections.emptyMap();
        }
        return aMap;
    }
}
