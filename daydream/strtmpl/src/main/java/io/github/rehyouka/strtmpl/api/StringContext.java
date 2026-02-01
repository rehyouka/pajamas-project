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

package io.github.rehyouka.strtmpl.api;


import java.util.Objects;

import io.github.rehyouka.pillow.api.Interpreter;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/4/3
 */
@FunctionalInterface
public interface StringContext extends Interpreter.Context {
    @Nullable
    Object doGetValue(@Nonnull String key);

    @Nullable
    default Object getValue(@Nonnull String key) {
        return this.doGetValue(Objects.requireNonNull(key));
    }
}