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

package io.github.rehyouka.auth.configure;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.http.HttpMethod;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import io.github.rehyouka.auth.utils.UriUtil;
import jakarta.annotation.Nullable;
import lombok.Getter;
import lombok.Setter;

/**
 * @author william
 * @since 2024/12/25
 */

public class Endpoint implements Serializable {
    @Serial
    private static final long serialVersionUID = -4679040698796840785L;
    @Getter
    private String pattern;
    @Setter
    @Getter
    private Set<HttpMethod> methods;

    public Endpoint(String pattern, Set<HttpMethod> methods) {
        this.pattern = UriUtil.normalize(pattern);
        this.methods = methods;
    }

    public Endpoint(String pattern) {
        this(pattern, null);
    }

    public Endpoint() {
        this(null, null);
    }

    public List<Pair<String, HttpMethod>> flatPairs() {
        if (StringUtils.isBlank(this.pattern) || CollectionUtils.isEmpty(this.methods)) {
            return Collections.emptyList();
        }
        return this.methods
                .stream()
                .filter(Objects::nonNull)
                .map(method -> Pair.of(this.pattern, method))
                .toList();
    }

    public void setPattern(@Nullable String pattern) {
        this.pattern = UriUtil.normalize(pattern);
    }
}
