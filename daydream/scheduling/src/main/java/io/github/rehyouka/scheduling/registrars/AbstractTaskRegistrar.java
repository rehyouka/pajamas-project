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

import java.util.Collection;
import java.util.Collections;

import io.github.rehyouka.scheduling.api.TaskRegistrar;
import io.github.rehyouka.scheduling.ex.InvalidParamException;
import io.github.rehyouka.scheduling.params.AbstractTaskParam;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2026/12/29
 */
@Slf4j
public abstract class AbstractTaskRegistrar implements TaskRegistrar {
    private Collection<Registry> registries;

    @Override
    public void refresh(@Nullable Collection<Registry> registries) throws InvalidParamException {
        log.debug("AbstractTaskRegistrar.refresh() beginning.");

        Collection<Registry> previousRegistries = this.assertRegistries(this.registries);
        Collection<Registry> updatedRegistries = this.assertRegistries(registries);
        log.trace("previousRegistries is " + previousRegistries + "; updatedRegistries is " + updatedRegistries);

        Diff diff = this.computeDiff(previousRegistries, updatedRegistries);
        log.trace("diff is " + diff);

        if (CollectionUtils.isNotEmpty(diff.inactiveRegistries())) {
            log.trace("start to unregister");
            this.unregister(diff.inactiveRegistries());
        }
        if (CollectionUtils.isNotEmpty(diff.activeRegistries())) {
            log.trace("start to register");
            this.register(diff.activeRegistries());
        }

        this.registries = updatedRegistries;
        log.debug("AbstractTaskRegistrar.refresh() ended.");
    }

    @Nonnull
    private Diff computeDiff(@Nonnull Collection<Registry> previousRegistries,
                             @Nonnull Collection<Registry> updatedRegistries) {

    }

    protected record Diff(@Nonnull Collection<Registry> activeRegistries,
                          @Nonnull Collection<Registry> inactiveRegistries) {
    }

    private Collection<Registry> assertRegistries(@Nullable Collection<Registry> registries) throws InvalidParamException {
        if (CollectionUtils.isEmpty(registries)) {
            return Collections.emptyList();
        }
        for (Registry registry : registries) {
            if (registry == null) {
                throw new InvalidParamException("registry is required.");
            }
            if (registry.param() == null) {
                throw new InvalidParamException("registry.param is required.");
            }
            if (registry.command() == null) {
                throw new InvalidParamException("registry.command is required.");
            }
            AbstractTaskParam param = (AbstractTaskParam) registry.param();
            if (StringUtils.isBlank(param.getTaskId())) {
                throw new InvalidParamException("registry.param.id is required.");
            }
            if (StringUtils.isBlank(param.getBeanName())) {
                throw new InvalidParamException("registry.param.beanName is required.");
            }
        }
        return registries;
    }
}
