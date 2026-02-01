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

package io.github.rehyouka.strtmpl.formatFactories;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.text.FieldPosition;

import io.github.rehyouka.strtmpl.ex.NamedFormatFactoryInterpretException;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/24
 */
public class JsonFormatFactory extends AbstractNamedFormatFactory {
    private final ObjectMapper objectMapper;

    public JsonFormatFactory(@Nullable ObjectMapper objectMapper) {
        this.objectMapper = ObjectUtils.firstNonNull(objectMapper, new ObjectMapper());
    }

    public JsonFormatFactory() {
        this(null);
    }

    @Override
    protected StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition pos, @Nullable String[] args) {
        boolean enablePretty = args != null && args.length > 0 && StringUtils.equalsIgnoreCase(args[0], "pretty");
        ObjectWriter writer = enablePretty ? this.objectMapper.writerWithDefaultPrettyPrinter() :
                this.objectMapper.writer();
        try {
            return toAppendTo.append(writer.writeValueAsString(obj));
        } catch (JsonProcessingException ex) {
            throw new NamedFormatFactoryInterpretException(ex);
        }
    }
}
