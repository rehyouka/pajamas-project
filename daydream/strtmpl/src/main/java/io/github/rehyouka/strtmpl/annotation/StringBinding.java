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

package io.github.rehyouka.strtmpl.annotation;

import java.util.ArrayList;
import java.util.List;

import io.github.rehyouka.strtmpl.api.StringContext;
import jakarta.annotation.Nonnull;
import lombok.Data;

/**
 * @author william
 * @since 2025/3/24
 */
@Data
public final class StringBinding {
    private String raw;
    private List<StringContext> contexts;
    private String finalString;

    public StringBinding() {
        this.contexts = new ArrayList<>();
    }

    public StringBinding addContext(@Nonnull StringContext context) {
        this.contexts.add(context);
        return this;
    }
}
