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

import org.aopalliance.aop.Advice;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RedissonClient;
import org.redisson.spring.cache.CacheConfig;
import org.redisson.spring.cache.RedissonSpringCacheManager;
import org.redisson.spring.starter.RedissonAutoConfiguration;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

import java.util.HashMap;
import java.util.Map;

import io.github.rehyouka.autoconfigure.bootstrap.PajamasPropertyNames;
import io.github.rehyouka.autoconfigure.properties.PajamasKVProperties;
import io.github.rehyouka.ctx.aop.AspectJAdvisorBuilder;
import io.github.rehyouka.kv.api.ClusterSynchronized;
import io.github.rehyouka.kv.api.GUIDGenerator;
import io.github.rehyouka.kv.configure.RedissonCacheConfigBuilder;
import io.github.rehyouka.kv.guid.AutoIncreaseIDGenerator;
import io.github.rehyouka.kv.lock.EventDrivenClusterSynchronizedAdvice;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/3/20
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.kv", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(ClusterSynchronized.class)
@AutoConfigureAfter(RedissonAutoConfiguration.class)
@EnableConfigurationProperties(PajamasKVProperties.class)
@RequiredArgsConstructor
public class PajamasKVAutoConfiguration implements ApplicationEventPublisherAware {
    private final Environment environment;

    private final PajamasKVProperties properties;
    private ApplicationEventPublisher eventPublisher;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.kv.cache-manager", name = "enabled",
            havingValue = "true")
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnMissingBean
    @Bean
    public RedissonSpringCacheManager pajamasRedissonCacheManager(RedissonClient client,
                                                                  ObjectProvider<RedissonCacheConfigBuilder> customizers) {
        Map<String, CacheConfig> configMap = new HashMap<>();
        customizers.forEach(builder -> configMap.put(builder.getName(), builder.build()));
        return new RedissonSpringCacheManager(client, configMap);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.kv.guid-generator", value = "enabled",
            havingValue = "true", matchIfMissing = true)
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnMissingBean
    @Bean
    public GUIDGenerator autoIncreaseIDGenerator(RedissonClient redissonClient) {
        return new AutoIncreaseIDGenerator(redissonClient);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.kv.cluster-synchronization", value =
            "enable-advice", havingValue = "true", matchIfMissing = true)
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnMissingBean(name = "pajamasClusterSynchronizedAdvice")
    @Bean
    public Advice pajamasClusterSynchronizedAdvice(RedissonClient redissonClient, StringTemplateFactory factory) {
        return new EventDrivenClusterSynchronizedAdvice(this.eventPublisher, redissonClient, factory);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.kv.cluster-synchronization", value =
            "enable-advisor", havingValue = "true", matchIfMissing = true)
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnBean(value = Advice.class, name = "pajamasClusterSynchronizedAdvice")
    @ConditionalOnMissingBean(name = "pajamasClusterSynchronizedAdvisor")
    @Bean
    public Advisor pajamasClusterSynchronizedAdvisor(@Qualifier("pajamasClusterSynchronizedAdvice") Advice advice) {
        PajamasKVProperties.ClusterSynchronization properties = this.properties.getClusterSynchronization();
        String expression = properties.getAspectJExpression();
        if (StringUtils.isBlank(expression)) {
            expression = "execution (* " + this.environment.getProperty(PajamasPropertyNames.BASE_PACKAGE_APP) +
                    "..services.*Service.*(..)) && @within(org.springframework.stereotype.Service) && @annotation(" +
                    "io.github.rehyouka.kv.api.ClusterSynchronized)";
        }
        return AspectJAdvisorBuilder
                .newBuilder()
                .pointcut(expression)
                .advice(advice)
                .build();
    }

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.eventPublisher = applicationEventPublisher;
    }
}
