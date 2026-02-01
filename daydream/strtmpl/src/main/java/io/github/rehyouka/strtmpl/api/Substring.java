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

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import io.github.rehyouka.strtmpl.ex.SubstringInitializeException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Getter;

/**
 * @author william
 * @since 2025/3/21
 */
@Getter
public class Substring {
    public static final String SLOT_OP = "{";
    public static final String SLOT_ED = "}";
    private static final String[] FORMAT_NAMES_INTERNAL = new String[]{"number", "date", "time", "choice"};
    private static final String SEPARATOR_PART = ",";
    private static final String SEPARATOR_PAIR = ":";

    private final String raw;
    private final Integer index;

    private final String name;
    private final String defaultValue;
    private final String formatName;
    private final String[] formatFeatures;

    private final boolean isSlot;
    private final boolean isExternalFormat;
    private final String pattern;

    public Substring(@Nonnull String raw, @Nullable Integer index) {
        if (StringUtils.isBlank(raw)) {
            throw new SubstringInitializeException("raw is required.");
        }
        this.raw = raw;
        this.index = index;
        this.isSlot = this.index != null;

        String name = null;
        String defaultValue = null;
        String formatName = null;
        String[] formatArgs = new String[0];
        boolean isExternalFormat = false;
        if (this.isSlot) {
            String partsString = extractPartsString(raw);
            String[] parts =
                    Arrays.stream(partsString.split(SEPARATOR_PART)).map(StringUtils::trim).toArray(String[]::new);
            String[] pairs =
                    Arrays.stream(parts[0].split(SEPARATOR_PAIR)).map(StringUtils::trim).toArray(String[]::new);
            if (pairs.length < 1 || pairs.length > 2) {
                throw new SubstringInitializeException("pair.length is neither 1 or 2, raw=" + raw);
            }

            name = pairs[0];
            defaultValue = pairs.length == 2 ? pairs[1] : null;
            formatName = parts.length >= 2 ? parts[1] : null;
            formatArgs = parts.length > 2 ? ArrayUtils.subarray(parts, 2, parts.length) : new String[0];
            isExternalFormat = StringUtils.isNotBlank(formatName) && !ArrayUtils.contains(FORMAT_NAMES_INTERNAL,
                    formatName);
        }

        this.name = name;
        this.defaultValue = defaultValue;
        this.formatName = formatName;
        this.formatFeatures = formatArgs;
        this.isExternalFormat = isExternalFormat;
        this.pattern = this.toPattern();
    }

    public Substring(@Nonnull String raw) {
        this(raw, null);
    }

    @Nonnull
    private static String extractPartsString(@Nonnull String raw) {
        String partsString = StringUtils.stripStart(raw, SLOT_OP);
        partsString = StringUtils.stripEnd(partsString, SLOT_ED);
        return partsString;
    }

    @Nonnull
    public String toPattern() {
        if (this.isSlot) {
            List<String> parts = new ArrayList<>();
            parts.add(this.index.toString());
            if (!this.isExternalFormat) {
                parts.add(this.formatName);
                if (ArrayUtils.isNotEmpty(this.formatFeatures)) {
                    parts.addAll(Arrays.asList(this.formatFeatures));
                }
            }
            String string = parts
                    .stream()
                    .filter(StringUtils::isNotBlank)
                    .map(StringUtils::trim)
                    .collect(Collectors.joining(SEPARATOR_PART));
            return SLOT_OP + string + SLOT_ED;
        } else {
            return this.raw;
        }
    }

    @Nonnull
    public String getKey() {
        if (!this.isSlot) {
            throw new SubstringInitializeException("non-slot substring is not supported to get key, raw=" + this.raw);
        }
        return StringUtils.firstNonBlank(this.name, this.index.toString());
    }
}