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

package io.github.rehyouka.ctx.property;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.rehyouka.ctx.api.PropertyChangedEvent;
import io.github.rehyouka.ctx.api.PropertyChangedListener;
import io.github.rehyouka.ctx.ex.MonitoringPropertyRegistrationException;
import io.github.rehyouka.ctx.ex.MonitoringPropertyUnregistrationException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @author Lord GPT
 * @since 2026/12/31
 */
@Slf4j
public class PropertyChangedMonitor {
    private final Map<String, Registration> registrations;

    public PropertyChangedMonitor() {
        this.registrations = new ConcurrentHashMap<>();
    }

    @EventListener
    public void onEnvironmentChange(EnvironmentChangeEvent event) {
        Set<String> changedKeys = event.getKeys();
        log.debug("Listened for the EnvironmentChangeEvent, changedKeys is " + changedKeys);
        if (CollectionUtils.isNotEmpty(changedKeys) && MapUtils.isNotEmpty(this.registrations)) {
            for (Map.Entry<String, Registration> entry : this.registrations.entrySet()) {
                Registration registration = entry.getValue();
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
        if (MapUtils.isNotEmpty(this.registrations)) {
            for (Map.Entry<String, Registration> entry : this.registrations.entrySet()) {
                Registration registration = entry.getValue();
                if (!registration.skipInitialLoading()) {
                    this.publishEvent(registration);
                }
            }
        }
    }

    private void publishEvent(@Nonnull Registration registration) {
        log.debug(registration + " is publishing event.");
        for (PropertyChangedListener listener : registration.listeners()) {
            log.trace("PropertyChangedListener[" + listener.getClass().getName() + "] invoked.");
            listener.onChanged(new PropertyChangedEvent(this));
        }
    }

    public void register(String key, String path, Collection<PropertyChangedListener> listeners,
                         Boolean skipInitialLoading) throws MonitoringPropertyRegistrationException {
        if (StringUtils.isBlank(key)) {
            throw new MonitoringPropertyRegistrationException("key is required.");
        }
        if (this.registrations.containsKey(key)) {
            throw new MonitoringPropertyRegistrationException("key duplicated.");
        }
        if (StringUtils.isBlank(path)) {
            throw new MonitoringPropertyRegistrationException("path is required, key is " + key + ".");
        }
        if (CollectionUtils.isEmpty(listeners)) {
            throw new MonitoringPropertyRegistrationException("listeners is empty, key is " + key + ".");
        }
        List<PropertyChangedListener> filteredListeners = listeners.stream().filter(Objects::nonNull).toList();
        if (CollectionUtils.isEmpty(filteredListeners)) {
            throw new MonitoringPropertyRegistrationException("filteredListeners is empty, key is " + key + ".");
        }
        if (skipInitialLoading == null) {
            throw new MonitoringPropertyRegistrationException("skipInitialLoading is required, key is " + key + ".");
        }
        this.registrations.put(key, new Registration(key, ConfigurationPropertyName.of(path), filteredListeners,
                skipInitialLoading));
    }

    public void unregister(String key) throws MonitoringPropertyUnregistrationException {
        if (StringUtils.isBlank(key)) {
            throw new MonitoringPropertyUnregistrationException("key is required.");
        }
        if (!this.registrations.containsKey(key)) {
            throw new MonitoringPropertyUnregistrationException("registration not exists");
        }
        this.registrations.remove(key);
    }

    private record Registration(String key, ConfigurationPropertyName propertyName,
                                Collection<PropertyChangedListener> listeners, boolean skipInitialLoading) {
        private boolean isRelated(@Nullable String path) {
            if (StringUtils.isBlank(path)) {
                return false;
            }
            ConfigurationPropertyName propertyName = ConfigurationPropertyName.of(path);
            return this.propertyName.equals(propertyName)
                    || this.propertyName.isAncestorOf(propertyName)
                    || propertyName.isAncestorOf(this.propertyName);
        }

        @Override
        public String toString() {
            return "Registration{" +
                    "key='" + key + '\'' +
                    ", propertyName=" + propertyName +
                    '}';
        }
    }
}