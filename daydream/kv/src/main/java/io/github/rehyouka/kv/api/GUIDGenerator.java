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

package io.github.rehyouka.kv.api;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletionStage;

import io.github.rehyouka.strtmpl.api.StringTemplate;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import io.github.rehyouka.strtmpl.contexts.MapContext;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/4/7
 */
public interface GUIDGenerator {
    String SEQUENCE_KEY_SPECIFICATION = "specification";
    String SEQUENCE_KEY_UNIQUE_KEY = "uniqueKey";
    StringTemplate TEMPLATE_NAMESPACE = StringTemplateFactory.INSTANCE_DEFAULT.create("PAJAMAS_GUID_{specification}");
    StringTemplate TEMPLATE_GUID = StringTemplateFactory.INSTANCE_DEFAULT.create("{specification}_{uniqueKey}");

    /**
     * @param specification specification
     * @return java.lang.String
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    String acquireOne(@Nullable String specification);

    /**
     * @param specification specification
     * @param size          size
     * @return java.util.List<java.lang.String>
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    List<String> acquireMany(@Nullable String specification, int size);

    /**
     * @param specification specification
     * @return java.util.concurrent.CompletionStage<java.lang.String>
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    CompletionStage<String> acquireOneAsync(@Nullable String specification);

    /**
     * @param specification specification
     * @param size          size
     * @return java.util.concurrent.CompletionStage<java.util.List < java.lang.String>>
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    CompletionStage<List<String>> acquireManyAsync(@Nullable String specification, int size);

    /**
     * @param specification specification
     * @return java.lang.String
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    default String determineNamespace(@Nullable String specification) {
        return Objects.requireNonNull(TEMPLATE_NAMESPACE.interpret(new MapContext(SEQUENCE_KEY_SPECIFICATION,
                specification)));
    }

    /**
     * @param specification specification
     * @param uniqueKey     uniqueKey
     * @return java.lang.String
     * @author william
     * @since 2024/4/10
     */
    @Nonnull
    default String fillGUID(@Nullable String specification, @Nonnull Object uniqueKey) {
        MapContext context = new MapContext();
        context.put(SEQUENCE_KEY_SPECIFICATION, specification);
        context.put(SEQUENCE_KEY_UNIQUE_KEY, uniqueKey);
        return Objects.requireNonNull(TEMPLATE_GUID.interpret(context));
    }
}
