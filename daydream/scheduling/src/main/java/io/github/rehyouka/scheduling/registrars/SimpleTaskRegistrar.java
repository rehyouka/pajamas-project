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

package io.github.rehyouka.scheduling.registrars;

import org.springframework.scheduling.TaskScheduler;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

import io.github.rehyouka.scheduling.commands.AbstractTaskCommand;
import io.github.rehyouka.scheduling.params.AbstractTaskParam;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/12/29
 */
@RequiredArgsConstructor
public class SimpleTaskRegistrar extends AbstractTaskRegistrar {
    private final TaskScheduler scheduler;
    private final Map<String, ? extends AbstractTaskCommand<?, ?>> commandBeans;

    @Override
    public void register(@Nonnull Collection<Registry> activeRegistries) {
        for (Registry registry : activeRegistries) {
            AbstractTaskParam param = registry.param();
            AbstractTaskCommand<?, ?> command = registry.command();
            if (param != null && command != null) {
                ScheduledFuture<?> future = this.scheduler.schedule(() -> command.execute(param), param.toTrigger());

            }
            if (future == null) {

            }

        }
    }

    @Override
    public void unregister(@Nonnull Collection<Registry> inactiveRegistries) {

    }

    @Nonnull
    @Override
    protected Diff computeDiff(@Nonnull Collection<Registry> previousRegistries,
                               @Nonnull Collection<Registry> currentRegistries) {
        return new Diff(currentRegistries, previousRegistries);
    }
}
