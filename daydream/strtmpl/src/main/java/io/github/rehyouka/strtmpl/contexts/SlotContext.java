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
import org.apache.commons.lang3.StringUtils;

import java.util.List;

import io.github.rehyouka.strtmpl.annotation.StringSlot;
import io.github.rehyouka.strtmpl.records.AnnotatedParameterRecord;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/29
 */
public class SlotContext extends MapContext {
    public SlotContext(@Nullable List<AnnotatedParameterRecord<StringSlot>> slots) {
        if (CollectionUtils.isNotEmpty(slots)) {
            for (AnnotatedParameterRecord<StringSlot> record : slots) {
                String key = record.annotation().key();
                Object value = record.value();
                if (StringUtils.isNotBlank(key)) {
                    this.put(key, value);
                }
            }
        }
    }
}
