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

package io.github.rehyouka.strtmpl.contexts;

import org.springframework.core.env.PropertyResolver;

import io.github.rehyouka.strtmpl.api.StringContext;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/4/5
 */
public class PropertyContext implements StringContext {
    private final PropertyResolver resolver;

    public PropertyContext(PropertyResolver resolver) {
        this.resolver = resolver;
    }

    @Nullable
    @Override
    public Object doGetValue(@Nonnull String key) {
        return this.resolver.containsProperty(key) ? this.resolver.getProperty(key) : null;
    }
}
