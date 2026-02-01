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

import org.apache.commons.collections4.CollectionUtils;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import io.github.rehyouka.pillow.api.Interpreter;
import io.github.rehyouka.strtmpl.contexts.StringContexts;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/21
 */
public class StringTemplate implements Interpreter<String, StringContext> {
    private final MessageFormat messageFormat;
    private final List<Substring> slots;
    private final List<StringContext> presetContexts;

    StringTemplate(@Nonnull MessageFormat messageFormat, @Nullable List<Substring> slots,
                   @Nullable List<StringContext> presetContexts) {
        this.messageFormat = Objects.requireNonNull(messageFormat);
        this.presetContexts = new ArrayList<>();
        this.slots = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(presetContexts)) {
            this.presetContexts.addAll(presetContexts);
        }
        if (CollectionUtils.isNotEmpty(slots)) {
            this.slots.addAll(slots);
        }
    }

    @Nonnull
    private static <T> List<T> array2List(@Nullable T[] array) {
        return array != null && array.length > 0 ? Arrays.stream(array).toList() : Collections.emptyList();
    }

    @Nullable
    @Override
    public String interpret(@Nullable StringContext... runtimeContexts) {
        Object[] arguments = null;
        if (CollectionUtils.isNotEmpty(this.slots)) {
            List<StringContext> mergeContexts = StringContexts.merge(array2List(runtimeContexts), this.presetContexts);
            if (CollectionUtils.isNotEmpty(mergeContexts)) {
                arguments = this.slots
                        .stream()
                        .map(slot -> this.getValueOrderly(slot, mergeContexts))
                        .toArray();
            }
        }
        return this.messageFormat.format(arguments);
    }

    @Nullable
    public String interpretSelf() {
        return this.interpret();
    }

    @Nullable
    private Object getValueOrderly(@Nonnull Substring slot, @Nonnull List<StringContext> mergeContexts) {
        for (StringContext context : mergeContexts) {
            Object value = context.getValue(slot.getKey());
            if (value != null) {
                return value;
            }
        }
        return slot.getDefaultValue();
    }
}
