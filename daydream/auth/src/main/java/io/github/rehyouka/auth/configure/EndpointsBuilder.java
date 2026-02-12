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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import io.github.rehyouka.pillow.configure.AbstractEzBuilder;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2025/1/18
 */
public class EndpointsBuilder extends AbstractEzBuilder<List<Endpoint>> {
    private final List<Endpoint> endpoints;

    private EndpointsBuilder() {
        this.endpoints = new ArrayList<>();
    }

    public static EndpointsBuilder newBuilder() {
        return new EndpointsBuilder();
    }

    public void add(@Nonnull Endpoint endpoint) {
        this.endpoints.add(Objects.requireNonNull(endpoint));
    }

    public void addAll(@Nonnull Collection<Endpoint> endpoints) {
        if (CollectionUtils.isNotEmpty(endpoints)) {
            this.endpoints.addAll(endpoints);
        }
    }

    @Override
    protected List<Endpoint> internalBuild() {
        return this.endpoints;
    }

    public interface Customizer extends AbstractEzBuilder.Customizer<List<Endpoint>, EndpointsBuilder> {
    }
}
