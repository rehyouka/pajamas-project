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

import io.github.rehyouka.pillow.collections.CollectionOperators;
import io.github.rehyouka.scheduling.api.TaskRegistrar;
import io.github.rehyouka.scheduling.ex.InvalidParamException;
import io.github.rehyouka.scheduling.ex.RegisterFailureException;
import io.github.rehyouka.scheduling.ex.RegistrarRefreshException;
import io.github.rehyouka.scheduling.ex.UnregisterFailureException;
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
    private Collection<Registration> registries;

    @Override
    public void refresh(@Nullable Collection<Registration> registries) throws RegistrarRefreshException {
        log.debug("AbstractTaskRegistrar.refresh() beginning.");

        Collection<Registration> previousRegistries = null;
        Collection<Registration> updatedRegistries = null;
        try {
            previousRegistries = this.assertRegistries(this.registries);
            updatedRegistries = this.assertRegistries(registries);
        } catch (InvalidParamException ipe) {
            throw new RegistrarRefreshException(ipe);
        }
        log.trace("previousRegistries is " + previousRegistries + "; updatedRegistries is " + updatedRegistries);

        Diff diff = this.computeDiff(previousRegistries, updatedRegistries);
        log.trace("diff is " + diff);

        Collection<Registration> inactiveRegistries = diff.inactiveRegistries();
        if (CollectionUtils.isNotEmpty(inactiveRegistries)) {
            log.trace("start to unregister");
            try {
                this.unregister(inactiveRegistries);
            } catch (UnregisterFailureException ufe) {
                if (!this.fallbackUnregister(inactiveRegistries, ufe)) {
                    throw new RegistrarRefreshException(ufe);
                }
            }
        }

        Collection<Registration> activeRegistries = diff.activeRegistries();
        if (CollectionUtils.isNotEmpty(activeRegistries)) {
            log.trace("start to register");
            try {
                this.register(activeRegistries);
            } catch (RegisterFailureException rfe) {
                if (!this.fallbackRegister(activeRegistries, rfe)) {
                    throw new RegistrarRefreshException(rfe);
                }
            }
        }

        this.registries = updatedRegistries;
        log.debug("AbstractTaskRegistrar.refresh() ended.");
    }

    @Nonnull
    private Diff computeDiff(@Nonnull Collection<Registration> previousRegistries,
                             @Nonnull Collection<Registration> updatedRegistries) {
        Collection<Registration> inactiveRegistries = CollectionOperators.difference(previousRegistries,
                updatedRegistries, Registration.EXTRACTOR_KEY);
        Collection<Registration> activeRegistries = CollectionOperators.difference(updatedRegistries, previousRegistries,
                Registration.EXTRACTOR_KEY);
        return new Diff(activeRegistries, inactiveRegistries);
    }

    protected record Diff(@Nonnull Collection<Registration> activeRegistries,
                          @Nonnull Collection<Registration> inactiveRegistries) {
    }

    private Collection<Registration> assertRegistries(@Nullable Collection<Registration> registries) throws InvalidParamException {
        if (CollectionUtils.isEmpty(registries)) {
            return Collections.emptyList();
        }
        for (Registration registration : registries) {
            if (registration == null) {
                throw new InvalidParamException("registration is required.");
            }
            if (registration.param() == null) {
                throw new InvalidParamException("registration.param is required.");
            }
            if (registration.command() == null) {
                throw new InvalidParamException("registration.command is required.");
            }
            AbstractTaskParam param = (AbstractTaskParam) registration.param();
            if (StringUtils.isBlank(param.getTaskId())) {
                throw new InvalidParamException("registration.param.id is required.");
            }
            if (StringUtils.isBlank(param.getBeanName())) {
                throw new InvalidParamException("registration.param.beanName is required.");
            }
        }
        return registries;
    }

    protected boolean fallbackUnregister(@Nonnull Collection<Registration> inactiveRegistries,
                                         @Nonnull UnregisterFailureException ufe) {
        return false;
    }

    protected boolean fallbackRegister(@Nonnull Collection<Registration> activeRegistries,
                                       @Nonnull RegisterFailureException rfe) {
        return false;
    }
}
