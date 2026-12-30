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

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.Trigger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ScheduledFuture;

import io.github.rehyouka.scheduling.commands.AbstractTaskCommand;
import io.github.rehyouka.scheduling.ex.RegisterFailureException;
import io.github.rehyouka.scheduling.ex.UnregisterFailureException;
import io.github.rehyouka.scheduling.params.AbstractTaskParam;
import io.github.rehyouka.scheduling.results.AbstractTaskResult;
import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2026/12/29
 */
@Slf4j
@RequiredArgsConstructor
public class SimpleTaskRegistrar extends AbstractTaskRegistrar {
    private final TaskScheduler scheduler;
    private final Map<String, ? extends AbstractTaskCommand<?, ?>> commandBeans;
    private final boolean interruptOnUnregister;
    private Collection<RegisteredTask> registeredTasks;

    @Override
    public void register(@Nonnull Collection<Registry> activeRegistries) throws RegisterFailureException {
        this.registeredTasks = new ArrayList<>();
        try {
            for (Registry registry : activeRegistries) {
                AbstractTaskParam param = (AbstractTaskParam) Objects.requireNonNull(registry.param());
                @SuppressWarnings("unchecked") AbstractTaskCommand<AbstractTaskParam, AbstractTaskResult> command =
                        (AbstractTaskCommand<AbstractTaskParam, AbstractTaskResult>) Objects.requireNonNull(registry.command());

                Trigger trigger = param.toTrigger();
                ScheduledFuture<?> future =
                        this.scheduler.schedule(() -> command.execute(param), trigger);
                if (future == null) {
                    throw new IllegalStateException("Failed to schedule task(param is " + param + ")");
                }
                this.registeredTasks.add(new RegisteredTask(param, future));
                log.trace("registered task(param is " + param + ")");
            }
        } catch (Exception ex) {
            throw new RegisterFailureException(ex);
        }
    }

    @Override
    public void unregister(@Nonnull Collection<Registry> inactiveRegistries) throws UnregisterFailureException {
        if (CollectionUtils.isEmpty(this.registeredTasks)) {
            throw new UnregisterFailureException("registeredTasks is empty.");
        }
        if (this.registeredTasks.size() < inactiveRegistries.size()) {
            throw new UnregisterFailureException("registeredTasks.size less than inactiveRegistries.size");
        }
        for (Registry registry : inactiveRegistries) {
            AbstractTaskParam param = (AbstractTaskParam) Objects.requireNonNull(registry.param());
            @SuppressWarnings("unchecked") AbstractTaskCommand<AbstractTaskParam, AbstractTaskResult> command =
                    (AbstractTaskCommand<AbstractTaskParam, AbstractTaskResult>) Objects.requireNonNull(registry.command());

            RegisteredTask task =
                    this.registeredTasks.stream().filter(aTask -> StringUtils.equals(aTask.param().getTaskId(),
                            param.getTaskId())).findFirst().orElseThrow(() -> new UnregisterFailureException("task " +
                            "cannot found by param.id, param is " + param));

            task.future.cancel(this.interruptOnUnregister);
            log.trace("unregistered task(param is " + param + ")");
        }
    }

    private record RegisteredTask(@Nonnull AbstractTaskParam param, @Nonnull ScheduledFuture<?> future) {
    }
}
