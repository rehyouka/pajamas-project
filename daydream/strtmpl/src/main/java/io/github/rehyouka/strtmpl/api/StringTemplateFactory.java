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
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.text.Format;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import io.github.rehyouka.strtmpl.contexts.StringContexts;
import io.github.rehyouka.strtmpl.ex.StringTemplateFactoryCreateException;
import io.github.rehyouka.strtmpl.formatFactories.AbstractNamedFormatFactory;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;

/**
 * @author william
 * @since 2025/3/21
 */
@Getter
public class StringTemplateFactory {
    public static final StringTemplateFactory INSTANCE_DEFAULT = new StringTemplateFactory(null, null);
    private final Map<String, AbstractNamedFormatFactory> formatFactoryRegistry;
    private final List<StringContext> presetContexts;

    public StringTemplateFactory(@Nullable List<? extends AbstractNamedFormatFactory> factories,
                                 @Nullable List<StringContext> presetContexts) {
        this.formatFactoryRegistry = new HashMap<>();
        this.presetContexts = ObjectUtils.firstNonNull(presetContexts, new ArrayList<>());
        if (CollectionUtils.isNotEmpty(factories)) {
            factories.forEach(this::registerFormatFactory);
        }
    }

    public StringTemplateFactory() {
        this(null, null);
    }

    @Nonnull
    private static List<Substring> parse(@Nullable String raw) {
        List<Substring> substrings = new ArrayList<>();
        if (StringUtils.isNotBlank(raw)) {

            char[] chars = raw.toCharArray();
            int bgnIdx = 0, endIdx = 0;
            String substring = null;
            boolean isSlot = false;
            int slotIdx = 0;
            while (bgnIdx < raw.length()) {
                substring = raw.substring(bgnIdx);
                isSlot = false;
                if (chars[bgnIdx] == '{') {
                    while (++endIdx < chars.length) {
                        if (chars[endIdx] == '}') {
                            substring = raw.substring(bgnIdx, ++endIdx);
                            isSlot = true;
                            break;
                        }
                    }
                } else {
                    while (++endIdx < chars.length) {
                        if (chars[endIdx] == '{') {
                            substring = raw.substring(bgnIdx, endIdx);
                            break;
                        }
                    }
                }
                substrings.add(new Substring(substring, isSlot ? slotIdx++ : null));
                bgnIdx = endIdx;
            }

        }
        return substrings;
    }

    public void registerFormatFactory(@Nullable AbstractNamedFormatFactory factory) {
        if (factory != null) {
            this.formatFactoryRegistry.put(factory.getName(), factory);
        }
    }

    @Nonnull
    public StringTemplate create(@Nonnull String raw, @Nullable List<StringContext> presetContexts) {
        if (StringUtils.isBlank(raw)) {
            throw new StringTemplateFactoryCreateException("raw is required.");
        }
        List<Substring> substrings = parse(raw);
        List<Substring> slots = substrings.stream().filter(Substring::isSlot).toList();
        String pattern = substrings.stream().map(Substring::getPattern).collect(Collectors.joining());
        MessageFormat messageFormat = new MessageFormat(pattern);
        this.loadExternalFormats(messageFormat, slots);
        List<StringContext> mergedContexts = StringContexts.merge(presetContexts, this.presetContexts);
        return new StringTemplate(messageFormat, slots, mergedContexts);
    }

    @Nonnull
    public StringTemplate create(@Nonnull String raw) {
        return this.create(raw, null);
    }

    private void loadExternalFormats(@Nonnull MessageFormat messageFormat, @Nullable List<Substring> slots) {
        if (CollectionUtils.isNotEmpty(slots)) {
            for (Substring slot : slots) {
                if (slot.isExternalFormat()) {
                    AbstractNamedFormatFactory formatFactory = this.formatFactoryRegistry.get(slot.getFormatName());
                    if (formatFactory == null) {
                        throw new StringTemplateFactoryCreateException("formatFactoryRegistry.get(formatName=" +
                                slot.getFormatName() + ") is null.");
                    }
                    Format format = formatFactory.getInstance(slot.getFormatFeatures());
                    messageFormat.setFormatByArgumentIndex(slot.getIndex(), format);
                }
            }
        }
    }

    public interface Customizer {
        void customize(@Nonnull StringTemplateFactory factory);
    }
}
