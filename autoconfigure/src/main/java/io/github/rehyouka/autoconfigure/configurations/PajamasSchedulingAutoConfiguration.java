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

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.rehyouka.autoconfigure.properties.PajamasSchedulingProperties;
import io.github.rehyouka.scheduling.api.TaskCommand;
import io.github.rehyouka.scheduling.api.TaskRegistrar;
import io.github.rehyouka.scheduling.params.CronTaskParam;
import io.github.rehyouka.scheduling.registrars.SpringTaskRegistrar;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/12/31
 */
@ConditionalOnClass(TaskCommand.class)
@ConditionalOnProperty(prefix = "io.github.rehyouka.scheduling", name = "enabled", havingValue = "true",
        matchIfMissing = true)
@EnableScheduling
@EnableConfigurationProperties(PajamasSchedulingProperties.class)
@RequiredArgsConstructor
public class PajamasSchedulingAutoConfiguration {
    private final PajamasSchedulingProperties properties;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.scheduling.scheduler", name = "enabled", havingValue = "true"
            , matchIfMissing = true)
    @ConditionalOnMissingClass
    @Bean
    public TaskScheduler pajamasScheduler() {
        PajamasSchedulingProperties.Scheduler properties = this.properties.getScheduler();
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(properties.getPoolSize());
        scheduler.setThreadNamePrefix(properties.getThreadNamePrefix());
        scheduler.setWaitForTasksToCompleteOnShutdown(properties.isAwaitTermination());
        scheduler.setAwaitTerminationSeconds(properties.getAwaitTerminationInSec());
        scheduler.setRemoveOnCancelPolicy(properties.isRemoveOnCancelPolicy());
        return scheduler;
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.scheduling.registrar", name = "enabled", havingValue = "true"
            , matchIfMissing = true)
    @ConditionalOnMissingClass
    @Bean
    public TaskRegistrar pajamasTaskRegistrar(TaskScheduler taskScheduler) {
        PajamasSchedulingProperties.Registrar properties = this.properties.getRegistrar();
        return new SpringTaskRegistrar(taskScheduler, properties.isInterruptOnUnregister());
    }

    @ConditionalOnBean(TaskRegistrar.class)
    @Bean
    public ApplicationRunner pajamasTaskRegistrarRunner(TaskRegistrar registrar, Map<String, TaskCommand<?, ?>> commandBeans) {
        List<CronTaskParam> params = this.properties.getTaskParams();
        List<TaskRegistrar.Registration> registrations = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(params) && MapUtils.isNotEmpty(commandBeans)) {
            params
                    .stream()
                    .filter(Objects::nonNull)
                    .map(param -> new TaskRegistrar.Registration(param, commandBeans.get(param.getBeanName())))
                    .forEach(registrations::add);
        }
        return args -> registrar.register(registrations);
    }
}
