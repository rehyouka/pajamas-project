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

package io.github.rehyouka.jdbc.jpa;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeConverter;

/**
 * @author william
 * @since 2026/2/25
 */
public abstract class AbstractJsonArrayAttributeConverter<T> implements AttributeConverter<List<T>, String> {
    private static final String EMPTY = "[]";
    private final ObjectMapper objectMapper;
    private final Class<T> elementClass;

    protected AbstractJsonArrayAttributeConverter(@Nullable ObjectMapper objectMapper, @Nonnull Class<T> elementClass) {
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
        this.elementClass = Objects.requireNonNull(elementClass);
    }

    protected AbstractJsonArrayAttributeConverter(@Nonnull Class<T> elementClass) {
        this(null, elementClass);
    }

    @Override
    public String convertToDatabaseColumn(List<T> attribute) {
        if (CollectionUtils.isEmpty(attribute)) {
            return EMPTY;
        }
        try {
            return this.objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException jpe) {
            throw new IllegalStateException("cannot convert list to json.", jpe);
        }
    }

    @Override
    public List<T> convertToEntityAttribute(String dbData) {
        if (StringUtils.isBlank(dbData)) {
            return Collections.emptyList();
        }
        try {
            return this.objectMapper.readValue(dbData,
                    this.objectMapper.getTypeFactory().constructCollectionType(List.class, this.elementClass));
        } catch (JsonProcessingException jpe) {
            throw new IllegalStateException("cannot convert json to list.", jpe);
        }
    }
}
