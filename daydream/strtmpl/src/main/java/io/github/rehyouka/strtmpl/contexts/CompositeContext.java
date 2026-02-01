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

import org.apache.commons.collections4.CollectionUtils;

import java.util.List;

import io.github.rehyouka.strtmpl.api.StringContext;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/3/29
 */
@RequiredArgsConstructor
public final class CompositeContext implements StringContext {
    private final List<StringContext> contexts;

    @Nullable
    @Override
    public Object doGetValue(@Nonnull String key) {
        for (StringContext context : this.contexts) {
            if (context != null) {
                Object value = context.getValue(key);
                if (value != null) {
                    return value;
                }
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(this.contexts);
    }
}
