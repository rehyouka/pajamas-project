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

package io.github.rehyouka.pillow.configure;

import org.apache.commons.collections4.IteratorUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import io.github.rehyouka.pillow.api.Builder;

/**
 * @author william
 * @since 2024/2/29
 */
public abstract class AbstractEzBuilder<T> implements Builder<T> {
    List<Customizer<T, AbstractEzBuilder<T>>> customizers;

    protected AbstractEzBuilder() {
        this.customizers = new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public AbstractEzBuilder<T> customizers(Iterator<? extends Customizer<T, ? extends AbstractEzBuilder<T>>> customizers) {
        this.customizers.clear();
        if (!IteratorUtils.isEmpty(customizers)) {
            IteratorUtils.toList(customizers)
                    .stream()
                    .map(customizer -> (Customizer<T, AbstractEzBuilder<T>>) customizer)
                    .forEach(this.customizers::add);
        }
        return this;
    }

    @Override
    public T build() {
        this.customizers.forEach(customizer -> customizer.customize(this));
        return this.internalBuild();
    }

    protected abstract T internalBuild();

    public interface Customizer<T, B extends AbstractEzBuilder<T>> extends io.github.rehyouka.pillow.api.Customizer<B> {
        @Override
        void customize(B builder);
    }
}
