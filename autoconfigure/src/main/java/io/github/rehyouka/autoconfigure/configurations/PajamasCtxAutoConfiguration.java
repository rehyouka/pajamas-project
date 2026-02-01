/*
 * Copyright 2025 the original author or authors.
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

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;

import io.github.rehyouka.autoconfigure.properties.PajamasCtxProperties;
import io.github.rehyouka.ctx.api.SelfProxyAware;
import io.github.rehyouka.ctx.bean.SelfProxyInjector;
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
}
