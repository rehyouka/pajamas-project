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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;

import io.github.rehyouka.pillow.spi.ObjectMapperProvider;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/4/15
 */
public final class JsonUtil {
    private static final ObjectMapper OBJECT_MAPPER;
    private static final TypeFactory TYPE_FACTORY;

    static {
        ServiceLoader<ObjectMapperProvider> loader = ServiceLoader.load(ObjectMapperProvider.class);
        ObjectMapperProvider provider = loader.findFirst().orElse(new ObjectMapperProvider() {
        });
        OBJECT_MAPPER = Objects.requireNonNull(provider.provide());
        TYPE_FACTORY = Objects.requireNonNull(OBJECT_MAPPER.getTypeFactory());
    }

    private JsonUtil() {
    }

    @Nonnull
    public static String stringify(@Nullable Object object) throws JsonProcessingException {
        return object != null ? OBJECT_MAPPER.writeValueAsString(object) : StringUtils.EMPTY;
    }

    @Nullable
    public static <T> T objectify(@Nullable String string, @Nonnull Class<T> clz) throws JsonProcessingException {
        return StringUtils.isNotBlank(string) ? OBJECT_MAPPER.readValue(string, clz) : null;
    }

    @Nullable
    public static <T> T objectifySilently(@Nullable String string, @Nonnull Class<T> clz) {
        try {
            return objectify(string, clz);
        } catch (JsonProcessingException jpe) {
            throw new RuntimeException(jpe);
        }
    }

    @Nullable
    public static <T> T objectify(@Nullable InputStream input, @Nonnull Class<T> clz) throws IOException {
        return input != null ? OBJECT_MAPPER.readValue(input, clz) : null;
    }

    @Nonnull
    public static <T> List<T> objectifyList(@Nullable String string, @Nonnull Class<T> clz) throws JsonProcessingException {
        return StringUtils.isNotBlank(string) ? OBJECT_MAPPER.readValue(string,
                TYPE_FACTORY.constructCollectionType(List.class, clz)) : Collections.emptyList();
    }

    @Nonnull
    public static <K, V> Map<K, V> objectifyMap(@Nullable String string, @Nonnull Class<K> keyClz,
                                                @Nonnull Class<V> valClz) throws JsonProcessingException {
        return StringUtils.isNotBlank(string) ? OBJECT_MAPPER.readValue(string,
                TYPE_FACTORY.constructMapType(Map.class, keyClz, valClz)) : Collections.emptyMap();
    }

    @Nonnull
    public static <K, V> Map<K, V> objectifyMap(@Nullable InputStream input, @Nonnull Class<K> keyClz,
                                                @Nonnull Class<V> valClz) throws IOException {
        return input != null ? OBJECT_MAPPER.readValue(input, TYPE_FACTORY.constructMapType(Map.class, keyClz,
                valClz)) : Collections.emptyMap();
    }

    @Nonnull
    public static Map<String, String> objectifyMap(@Nullable InputStream input) throws IOException {
        return objectifyMap(input, String.class, String.class);
    }

    @Nonnull
    public static byte[] toBytes(@Nullable Object object) throws JsonProcessingException {
        return object != null ? OBJECT_MAPPER.writeValueAsBytes(object) : new byte[0];
    }
}
