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

package io.github.rehyouka.autoconfigure.configurations;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnCloudPlatform;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.cloud.CloudPlatform;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.client.RestTemplate;

import io.github.rehyouka.autoconfigure.properties.PajamasCloudProperties;
import io.github.rehyouka.pillow.api.Customizer;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/3/2
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.cloud", name = "enabled", havingValue = "true", matchIfMissing =
        true)
@ConditionalOnClass(EnableDiscoveryClient.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(PajamasCloudProperties.class)
@RequiredArgsConstructor
public class PajamasCloudAutoConfiguration {
    private final PajamasCloudProperties properties;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.cloud.rest-template", name = "enabled", havingValue = "true",
            matchIfMissing = true)
    @Order
    @Bean
    public RestTemplateBuilderCustomizer pajamasRestTemplateBuilderCustomizer() {
        PajamasCloudProperties.RestTemplate restTemplate = this.properties.getRestTemplate();
        return builder -> builder
                .setConnectTimeout(restTemplate.getConnectionTimeout())
                .setReadTimeout(restTemplate.getReadTimeout());
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.cloud.rest-template", name = "enabled", havingValue = "true",
            matchIfMissing = true)
    @ConditionalOnCloudPlatform(CloudPlatform.KUBERNETES)
    @ConditionalOnMissingBean
    // LoadBalanced by Kubernetes DNS
    @Lazy
    @Order(Ordered.LOWEST_PRECEDENCE - 1)
    @Bean
    public RestTemplate pajamasKubeRestTemplate(RestTemplateBuilder builder,
                                                ObjectProvider<RestTemplateBuilderCustomizer> customizers) {
        return this.buildRestTemplate(builder, customizers);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.cloud.rest-template", name = "enabled", havingValue = "true",
            matchIfMissing = true)
    @ConditionalOnMissingBean
    @LoadBalanced
    @Lazy
    @Order
    @Bean
    public RestTemplate pajamasDefaultRestTemplate(RestTemplateBuilder builder,
                                                   ObjectProvider<RestTemplateBuilderCustomizer> customizers) {
        return this.buildRestTemplate(builder, customizers);
    }

    private RestTemplate buildRestTemplate(RestTemplateBuilder builder,
                                           ObjectProvider<RestTemplateBuilderCustomizer> customizers) {
        customizers.forEach(customizer -> customizer.customize(builder));
        return builder.build();
    }

    public interface RestTemplateBuilderCustomizer extends Customizer<RestTemplateBuilder> {
    }
}
