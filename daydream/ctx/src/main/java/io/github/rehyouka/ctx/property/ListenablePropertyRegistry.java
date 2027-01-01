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
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.source.ConfigurationPropertyName;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import io.github.rehyouka.ctx.api.PropertyChangedListener;
import io.github.rehyouka.ctx.ex.MonitoringPropertyRegistrationException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public class ListenablePropertyRegistry implements java.lang.Iterable<ListenablePropertyRegistry.Registration> {
    private final Map<String, Registration> registrations;

    public ListenablePropertyRegistry() {
        this.registrations = new ConcurrentHashMap<>();
    }

    public void register(String path, Collection<PropertyChangedListener> listeners,
                         Boolean skipInitialLoading) throws MonitoringPropertyRegistrationException {
        if (StringUtils.isBlank(path)) {
            throw new MonitoringPropertyRegistrationException("path is required.");
        }
        if (this.registrations.containsKey(path)) {
            throw new MonitoringPropertyRegistrationException("path(" + path + ") duplicated.");
        }
        if (CollectionUtils.isEmpty(listeners)) {
            throw new MonitoringPropertyRegistrationException("listeners is empty, path is " + path + ".");
        }
        List<PropertyChangedListener> filteredListeners = listeners.stream().filter(Objects::nonNull).toList();
        if (CollectionUtils.isEmpty(filteredListeners)) {
            throw new MonitoringPropertyRegistrationException("filteredListeners is empty, path is " + path + ".");
        }
        if (skipInitialLoading == null) {
            throw new MonitoringPropertyRegistrationException("skipInitialLoading is required, path is " + path + ".");
        }
        this.registrations.put(path, new Registration(ConfigurationPropertyName.of(path), filteredListeners,
                skipInitialLoading));
    }

    @Nonnull
    @Override
    public Iterator<Registration> iterator() {
        return this.registrations.values().iterator();
    }

    public record Registration(ConfigurationPropertyName propertyName,
                               Collection<PropertyChangedListener> listeners, boolean skipInitialLoading) {
        boolean isRelated(@Nullable String path) {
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
                    "propertyName=" + propertyName +
                    '}';
        }
    }
}