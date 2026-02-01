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

package io.github.rehyouka.pillow.utils;

import org.apache.commons.lang3.ObjectUtils;

import java.util.function.Function;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/12
 */
public final class FunctionUtil {
    private FunctionUtil() {
    }

    @Nullable
    public static <P, R> R applyIfNonnull(@Nullable P param, @Nullable Function<P, R> fn) {
        return param != null && fn != null ? fn.apply(param) : null;
    }

    @Nonnull
    public static <P, R> R applyOrElse(@Nullable P param, @Nullable Function<P, R> fn, @Nonnull R defaultValue) {
        R value = applyIfNonnull(param, fn);
        return ObjectUtils.firstNonNull(value, defaultValue);
    }
}
