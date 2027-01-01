/*
 * Copyright 2027 the original author or authors.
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

package io.github.rehyouka.ctx.property;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;

import java.util.Objects;
import java.util.Set;

import io.github.rehyouka.ctx.api.PropertyChangedEvent;
import io.github.rehyouka.ctx.api.PropertyChangedListener;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @author Lord GPT
 * @since 2026/12/31
 */
@Slf4j
public class PropertyChangedMonitor {

    private final ListenablePropertyRegistry registry;

    public PropertyChangedMonitor(ListenablePropertyRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    @EventListener
    public void onEnvironmentChange(EnvironmentChangeEvent event) {
        Set<String> changedKeys = event.getKeys();
        log.debug("Listened for the EnvironmentChangeEvent, changedKeys is " + changedKeys);
        if (CollectionUtils.isNotEmpty(changedKeys)) {
            for (ListenablePropertyRegistry.Registration registration : this.registry) {
                if (changedKeys.stream().anyMatch(registration::isRelated)) {
                    this.publishEvent(registration);
                }
            }
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.debug("Listened for the ApplicationReadyEvent, all registration.listeners whose skipInitialLoading field " +
                "is set to false will be invoked.");
        for (ListenablePropertyRegistry.Registration registration : this.registry) {
            if (!registration.skipInitialLoading()) {
                this.publishEvent(registration);
            }
        }
    }

    private void publishEvent(@Nonnull ListenablePropertyRegistry.Registration registration) {
        log.debug(registration + " is publishing event.");
        PropertyChangedEvent event = new PropertyChangedEvent(this, registration);
        for (PropertyChangedListener listener : registration.listeners()) {
            log.trace("PropertyChangedListener[" + listener.getClass().getName() + "] invoked.");
            listener.onChanged(event);
        }
    }

/*
    public void unregister(String key) throws MonitoringPropertyUnregistrationException {
        if (StringUtils.isBlank(key)) {
            throw new MonitoringPropertyUnregistrationException("key is required.");
        }
        if (!this.registrations.containsKey(key)) {
            throw new MonitoringPropertyUnregistrationException("registration not exists");
        }
        this.registrations.remove(key);
    }
*/


}