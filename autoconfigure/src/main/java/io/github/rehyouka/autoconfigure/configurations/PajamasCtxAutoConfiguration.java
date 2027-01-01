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

package io.github.rehyouka.autoconfigure.configurations;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Map;

import io.github.rehyouka.autoconfigure.properties.PajamasCtxProperties;
import io.github.rehyouka.ctx.api.PropertyChangedListener;
import io.github.rehyouka.ctx.api.SelfProxyAware;
import io.github.rehyouka.ctx.bean.SelfProxyInjector;
import io.github.rehyouka.ctx.ex.MonitoringPropertyRegistrationException;
import io.github.rehyouka.ctx.property.ListenablePropertyRegistry;
import io.github.rehyouka.ctx.property.PropertyChangedMonitor;
import io.github.rehyouka.pillow.collections.CollectionOperators;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2024/4/15
 */
@ConditionalOnClass(SelfProxyAware.class)
@ConditionalOnProperty(prefix = "io.github.rehyouka.ctx", name = "enabled", havingValue = "true",
        matchIfMissing = true)
@EnableConfigurationProperties(PajamasCtxProperties.class)
@RequiredArgsConstructor
public class PajamasCtxAutoConfiguration {
    private final PajamasCtxProperties properties;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.ctx", name = "enable-self-proxy-injector",
            havingValue = "true", matchIfMissing = true)
    @Bean
    public ApplicationListener<ApplicationReadyEvent> pajamasSelfProxyInjector() {
        return new SelfProxyInjector();
    }


    @ConditionalOnProperty(prefix = "io.github.rehyouka.ctx.property-monitoring", name = "enabled", havingValue =
            "true")
    @ConditionalOnClass(EnvironmentChangeEvent.class)
    @Bean
    public PropertyChangedMonitor pajamasPropertyChangedMonitor(Map<String, PropertyChangedListener> listenerBeans)
            throws MonitoringPropertyRegistrationException {
        List<PajamasCtxProperties.PropertyMonitoring.Property> properties =
                this.properties.getPropertyMonitoring().getProperties();
        ListenablePropertyRegistry registry = new ListenablePropertyRegistry();
        if (CollectionUtils.isNotEmpty(properties) && MapUtils.isNotEmpty(listenerBeans)) {
            for (PajamasCtxProperties.PropertyMonitoring.Property property : properties) {
                if (property != null) {
                    registry.register(property.getPropertyPath(), CollectionOperators.getMany(listenerBeans,
                            property.getBeanNames()), property.getSkipInitialLoading());
                }
            }
        }
        return new PropertyChangedMonitor(registry);
    }
}
