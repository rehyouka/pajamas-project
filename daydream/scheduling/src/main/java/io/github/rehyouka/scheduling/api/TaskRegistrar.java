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

package io.github.rehyouka.scheduling.api;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Collection;

import io.github.rehyouka.scheduling.ex.ParamRetrievalException;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2026/12/29
 */
public interface TaskRegistrar {
    default void refresh() throws ParamRetrievalException {
        Collection<Pair<? extends TaskCommand<?, ?>, ? extends TaskParam>> mappings = this.fetchMappings();
        
    }

    @Nonnull
    Collection<Pair<? extends TaskCommand<?,?>, ? extends TaskParam>> fetchMappings() throws ParamRetrievalException;

    void register(@Nonnull Collection<Pair<? extends TaskCommand<?,?>, ? extends TaskParam>> mappings);
}
