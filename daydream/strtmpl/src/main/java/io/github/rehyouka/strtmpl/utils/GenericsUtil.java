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

package io.github.rehyouka.strtmpl.utils;

import java.util.Collection;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/29
 */
public final class GenericsUtil {
    private GenericsUtil() {
    }

    public static <T> boolean isArrayInstanceOf(@Nullable Object obj, @Nonnull Class<T> aClass) {
        return obj != null && obj.getClass().isArray() && aClass.isAssignableFrom(obj.getClass().getComponentType());
    }

    public static <T> boolean isCollectionInstanceOf(@Nullable Object obj, @Nonnull Class<T> aClass) {
        if (obj instanceof Collection) {
            for (Object aObj : (Collection<?>) obj) {
                if (aObj != null && !aClass.isAssignableFrom(aObj.getClass())) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
