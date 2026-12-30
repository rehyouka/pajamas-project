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

import java.util.Collection;

import io.github.rehyouka.scheduling.commands.AbstractTaskCommand;
import io.github.rehyouka.scheduling.ex.InvalidParamException;
import io.github.rehyouka.scheduling.ex.RegisterFailureException;
import io.github.rehyouka.scheduling.ex.UnregisterFailureException;
import io.github.rehyouka.scheduling.params.AbstractTaskParam;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2026/12/29
 */
public interface TaskRegistrar {
    void refresh(@Nonnull Collection<Registry> updatedRegistries) throws InvalidParamException;

    void register(@Nonnull Collection<Registry> activeRegistries) throws RegisterFailureException;

    void unregister(@Nonnull Collection<Registry> inactiveRegistries) throws UnregisterFailureException;

    record Registry(@Nullable TaskParam param, @Nullable TaskCommand<? extends TaskParam, ? extends TaskResult> command) {
    }
}
