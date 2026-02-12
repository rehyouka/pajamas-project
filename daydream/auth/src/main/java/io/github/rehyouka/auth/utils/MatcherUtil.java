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

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import io.github.rehyouka.auth.configure.Endpoint;
import io.github.rehyouka.auth.entities.EndpointEntity;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2026/2/7
 */
public final class MatcherUtil {
    private MatcherUtil() {}

    @Nonnull
    public static RequestMatcher of(@Nonnull HttpMethod httpMethod, @Nonnull String pattern) {
        return AntPathRequestMatcher.antMatcher(httpMethod, pattern);
    }

    @Nonnull
    public static RequestMatcher of(@Nonnull String httpMethod, @Nonnull String pattern) {
        return of(HttpMethod.valueOf(httpMethod), pattern);
    }

    @Nonnull
    public static RequestMatcher ofEndpointEntity(@Nonnull EndpointEntity entity) {
        String pattern = UriUtil.join(entity.getGroup(), entity.getAppName(), entity.getPattern());
        return of(entity.getMethod(), pattern);
    }

    @Nonnull
    public static List<? extends RequestMatcher> ofEndpoint(@Nonnull Endpoint endpoint) {
        if (StringUtils.isBlank(endpoint.getPattern()) || CollectionUtils.isEmpty(endpoint.getMethods())) {
            return Collections.emptyList();
        }
        return endpoint
                .getMethods()
                .stream()
                .filter(Objects::nonNull)
                .map(method -> of(method, endpoint.getPattern()))
                .toList();
    }
}
