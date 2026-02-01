/*
 * Copyright 2025 the original author or authors.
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

package io.github.rehyouka.autoconfigure.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.PropertyResolver;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2024/6/29
 */
@Slf4j
public final class ContextUtil {
    private static final Pattern PATTERN_PLACEHOLDER;
    @Setter
    private static PropertyResolver PROPERTY_RESOLVER;

    static {
        PATTERN_PLACEHOLDER = Pattern.compile("\\$\\{([^}]+)}");
    }

    private ContextUtil() {
    }

    public static void setReqCtxAttr(String name, Object value) {
        Objects.requireNonNull(RequestContextHolder.getRequestAttributes())
                .setAttribute(name, value, RequestAttributes.SCOPE_REQUEST);
    }

    public static void setReqCtxAttr(String name) {
        setReqCtxAttr(name, true);
    }

    @Nullable
    public static <T> T getReqCtxAttr(@Nullable String name, @Nullable Class<T> valueClass) {
        if (StringUtils.isNotBlank(name) && valueClass != null) {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                Object attributeValue = requestAttributes.getAttribute(name, RequestAttributes.SCOPE_REQUEST);
                if (attributeValue != null) {
                    return valueClass.cast(attributeValue);
                }
            }
        }
        return null;
    }

    public static boolean containsReqCtxAttr(@Nullable String name) {
        return getReqCtxAttr(name, Object.class) != null;
    }

    public static void rmReqCtxAttr(String name) {
        Objects.requireNonNull(RequestContextHolder.getRequestAttributes()).removeAttribute(name,
                RequestAttributes.SCOPE_REQUEST);
    }

    public static HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attrs != null;
        return attrs.getRequest();
    }

    public static String getAppCtxProperty(String key) {
        return PROPERTY_RESOLVER.getProperty(key, String.class);
    }

    public static String getAppCtxPropertyIfWrapped(String expression) {
        if (StringUtils.isNotBlank(expression)) {
            Matcher matcher = PATTERN_PLACEHOLDER.matcher(expression);
            if (matcher.find()) {
                return getAppCtxProperty(matcher.group(1));
            }
        }
        return expression;
    }
}
