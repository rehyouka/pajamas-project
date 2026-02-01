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

import org.apache.commons.lang3.StringUtils;

import java.text.FieldPosition;
import java.text.Format;
import java.text.ParsePosition;

import io.github.rehyouka.strtmpl.ex.NamedFormatFactoryInitializeException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;

/**
 * @author william
 * @since 2025/3/23
 */
@Getter
public abstract class AbstractNamedFormatFactory {
    private static final String SUFFIX_NAME_FACTORY = "FormatFactory";
    private final String name;

    protected AbstractNamedFormatFactory(@Nullable String name) {
        this.name = StringUtils.isNotBlank(name) ? name : this.extractName();
    }

    protected AbstractNamedFormatFactory() {
        this(null);
    }


    protected abstract StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition pos,
                                           @Nullable String[] args);

    @Nonnull
    public Format getInstance(@Nullable String[] args) {
        return new Format() {
            @Override
            public StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition pos) {
                return AbstractNamedFormatFactory.this.format(obj, toAppendTo, pos, args);
            }

            @Override
            public Object parseObject(String source, ParsePosition pos) {
                return null;
            }
        };
    }

    @Nonnull
    public Format getInstance() {
        return this.getInstance(null);
    }

    @Nonnull
    private String extractName() {
        String className = this.getClass().getSimpleName();
        if (!StringUtils.endsWith(className, SUFFIX_NAME_FACTORY)) {
            throw new NamedFormatFactoryInitializeException("custom NamedFormatFactory suffix naming is illegal, " +
                    "className=" + className);
        }
        String prefix = StringUtils.stripEnd(className, SUFFIX_NAME_FACTORY);
        if (StringUtils.isBlank(prefix)) {
            throw new NamedFormatFactoryInitializeException("custom NamedFormatFactory prefix naming is illegal, " +
                    "className=" + className);
        }
        return StringUtils.uncapitalize(prefix);
    }
}