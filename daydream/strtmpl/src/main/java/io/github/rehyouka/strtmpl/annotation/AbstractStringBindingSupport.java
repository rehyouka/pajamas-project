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

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import io.github.rehyouka.strtmpl.api.StringContext;
import io.github.rehyouka.strtmpl.api.StringTemplate;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import io.github.rehyouka.strtmpl.contexts.CompositeContext;
import io.github.rehyouka.strtmpl.contexts.ReflectContext;
import io.github.rehyouka.strtmpl.contexts.SlotContext;
import io.github.rehyouka.strtmpl.ex.StringBindingInitializeException;
import io.github.rehyouka.strtmpl.ex.StringBindingInterpretException;
import io.github.rehyouka.strtmpl.ex.StringSlotInterpretException;
import io.github.rehyouka.strtmpl.records.AnnotatedParameterRecord;
import io.github.rehyouka.strtmpl.utils.AnnotatedMethodArgUtil;
import io.github.rehyouka.strtmpl.utils.GenericsUtil;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;

/**
 * @author william
 * @since 2025/3/26
 */
@Getter
public abstract class AbstractStringBindingSupport {
    private final StringTemplateFactory factory;

    protected AbstractStringBindingSupport(@Nullable StringTemplateFactory factory) {
        this.factory = ObjectUtils.firstNonNull(factory, StringTemplateFactory.INSTANCE_DEFAULT);
    }

    protected AbstractStringBindingSupport() {
        this(null);
    }

    @Nonnull
    private static CompositeContext obtainCompositeContext(@Nullable Object[] args) {
        List<StringContext> contexts = new ArrayList<>();
        if (args != null) {
            for (Object arg : args) {
                if (arg != null) {
                    boolean isInstance = arg instanceof StringContext;
                    boolean isArray = GenericsUtil.isArrayInstanceOf(arg, StringContext.class);
                    boolean isCollection = GenericsUtil.isCollectionInstanceOf(arg, StringContext.class);
                    if (isInstance || isArray || isCollection) {
                        assertContextWithoutStringSlot(arg);
                        if (isInstance) {
                            contexts.add((StringContext) arg);
                        }
                        if (isArray) {
                            contexts.addAll(Arrays.asList((StringContext[]) arg));
                        }
                        if (isCollection) {
                            contexts.addAll((Collection<StringContext>) arg);
                        }
                    }
                }
            }
        }
        return new CompositeContext(contexts.stream().filter(Objects::nonNull).toList());
    }

    private static void assertContextWithoutStringSlot(@Nonnull Object arg) {
        if (arg.getClass().isAnnotationPresent(StringSlot.class)) {
            throw new StringSlotInterpretException("StringContext is not allowed to annotated with " +
                    "@StringSlot.");
        }
    }

    @Nullable
    protected static StringBinding extractBinding(@Nullable Object[] args) {
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof StringBinding) {
                    return (StringBinding) arg;
                }
            }
        }
        return null;
    }

    @Nonnull
    protected List<AnnotatedParameterRecord<StringSlot>> lookupSlots(@Nonnull Method method, @Nonnull Object[] args) {
        List<AnnotatedParameterRecord<StringSlot>> records = AnnotatedMethodArgUtil.extractAnnotatedParameters(method
                , args, StringSlot.class);
        for (AnnotatedParameterRecord<StringSlot> record : records) {
            if (StringUtils.isBlank(record.annotation().key())) {
                throw new StringBindingInterpretException("@StringSlot.key() is blank.");
            }
        }
        return records;
    }

    @Nonnull
    protected StringBinding buildBinding(@Nonnull Method method, @Nonnull Object[] args) {
        StringBinding binding = extractBinding(args);
        if (binding == null) {
            throw new StringBindingInitializeException("As an arg, StringBinding is required.");
        }

        io.github.rehyouka.strtmpl.annotation.StringTemplate templateAnnotation =
                method.getAnnotation(io.github.rehyouka.strtmpl.annotation.StringTemplate.class);
        if (templateAnnotation == null) {
            throw new StringBindingInitializeException("@StringTemplate is required.");
        }
        if (StringUtils.isBlank(templateAnnotation.raw())) {
            throw new StringBindingInitializeException("@StringTemplate.raw() is blank.");
        }

        List<AnnotatedParameterRecord<StringSlot>> records = this.lookupSlots(method, args);

        binding.setRaw(templateAnnotation.raw());
        binding.addContext(new SlotContext(records));
        binding.addContext(obtainCompositeContext(args));
        binding.addContext(new ReflectContext().loadClassName(method.getDeclaringClass()).loadMethodName(method));
        return binding;
    }

    @Nullable
    protected String interpretByBinding(@Nonnull StringBinding binding) {
        StringTemplate template = this.factory.create(binding.getRaw(), binding.getContexts());
        String finalString = template.interpretSelf();
        binding.setFinalString(finalString);
        return finalString;
    }
}
