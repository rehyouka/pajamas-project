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

package io.github.rehyouka.auth.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.stream.Collectors;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/2/6
 */
public final class UriUtil {
    private static final String SEPARATOR = "/";
    private static final String EMPTY = "/";

    private UriUtil() {
    }

    @Nonnull
    public static String strip(@Nullable String part) {
        if (StringUtils.isBlank(part)) {
            return StringUtils.EMPTY;
        }
        return StringUtils.strip(part, SEPARATOR);
    }

    @Nonnull
    public static String normalize(@Nullable String uri) {
        return SEPARATOR + strip(uri);
    }

    @Nonnull
    public static String join(@Nullable String... parts) {
        if (parts == null || parts.length == 0) {
            return EMPTY;
        }
        return normalize(Arrays
                .stream(parts)
                .filter(StringUtils::isNotBlank)
                .map(UriUtil::strip)
                .collect(Collectors.joining(SEPARATOR)));
    }
}
