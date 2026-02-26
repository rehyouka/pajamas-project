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

import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.TransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.interceptor.TransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import java.time.Duration;

import javax.sql.DataSource;

import io.github.rehyouka.autoconfigure.bootstrap.PajamasPropertyNames;
import io.github.rehyouka.autoconfigure.properties.PajamasJdbcProperties;
import io.github.rehyouka.ctx.aop.AspectJAdvisorBuilder;
import io.github.rehyouka.jdbc.api.AbstractEntity;
import io.github.rehyouka.jdbc.api.WithoutDataSource;
import io.github.rehyouka.jdbc.configure.H2DataSourceBuilder;
import io.github.rehyouka.jdbc.jpa.RepoFactoryBean;
import io.github.rehyouka.jdbc.jpa.UserAuditorAware;
import io.github.rehyouka.jdbc.tx.NameMatchTransactionAttributeSourceBuilder;
import io.github.rehyouka.jdbc.tx.RuleBasedTransactionAttributeConfig;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/3/16
 */
@ConditionalOnClass(AbstractEntity.class)
@ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc", name = "enabled", havingValue = "true", matchIfMissing =
        true)
@ConditionalOnMissingBean(annotation = WithoutDataSource.class)
@EntityScan(basePackages = {"io.github.rehyouka.auth.entities", "${" + PajamasPropertyNames.BASE_PACKAGE_APP + "}"})
@EnableJpaRepositories(basePackages = {"io.github.rehyouka.auth.repos",
        "${" + PajamasPropertyNames.BASE_PACKAGE_APP + "}"}, repositoryFactoryBeanClass = RepoFactoryBean.class)
@EnableJpaAuditing
@EnableTransactionManagement(proxyTargetClass = true)
@EnableConfigurationProperties(PajamasJdbcProperties.class)
@RequiredArgsConstructor
public class PajamasJdbcAutoConfiguration {
    private final PajamasJdbcProperties properties;
    private final Environment environment;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.data-source", name = "enable-h2", havingValue = "true",
            matchIfMissing = true)
    @Bean
    public DataSource pajamasDataSource(@Value("${spring.application.name}") String appName,
                                        ObjectProvider<H2DataSourceBuilder.Customizer> customizers) {
        PajamasJdbcProperties.DataSource dataSource = this.properties.getDataSource();
        H2DataSourceBuilder builder = H2DataSourceBuilder
                .newBuilder()
                .embeddedMode()
                .workDir("db/" + appName)
                .username(dataSource.getUsername())
                .password(dataSource.getPassword())
                .connectionTimeoutMs(dataSource.getConnectionTimeout().toMillis())
                .idleTimeoutMs(dataSource.getIdleTimeout().toMillis())
                .maxPoolSize(dataSource.getMaxPoolSize());
        return builder.customizers(customizers.orderedStream().iterator()).build();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.jpa", name = "enableUser-auditor-aware", havingValue =
            "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public AuditorAware<Long> pajamasUserAuditorAware() {
        return new UserAuditorAware(() -> this.properties.getJpa().getDefaultUserId());
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.tx", name = "enable-configurable-customizer",
            havingValue = "true")
    @Bean
    public NameMatchTransactionAttributeSourceBuilder.Customizer pajamasTxAttrSrcBuilderConfigurableCustomizer() {
        return builder -> builder.addAll(this.properties.getTx().getConfigs());
    }

    @SuppressWarnings("unchecked")
    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.tx", name = "enable-default-customizer", havingValue =
            "true", matchIfMissing = true)
    @Bean
    public NameMatchTransactionAttributeSourceBuilder.Customizer pajamasTxAttrSrcBuilderDefaultCustomizer() {
        return builder -> builder
                .add(RuleBasedTransactionAttributeConfig
                        .builder()
                        .matchNames(new String[]{"find*", "page*", "query*", "export*", "get*"})
                        .propagation(Propagation.NOT_SUPPORTED)
                        .readOnly(true)
                        .timeout(Duration.ofSeconds(25L))
                        .build()
                )
                .add(RuleBasedTransactionAttributeConfig
                        .builder()
                        .matchNames(new String[]{"*"})
                        .propagation(Propagation.REQUIRED)
                        .timeout(Duration.ofSeconds(25L))
                        .rollbackForClasses(new Class[]{Exception.class})
                        .build()
                );
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.tx", name = "enable-advice", havingValue = "true",
            matchIfMissing = true)
    @Bean(name = "pajamasTransactionInterceptor")
    public TransactionInterceptor pajamasTransactionInterceptor(
            ObjectProvider<NameMatchTransactionAttributeSourceBuilder.Customizer> customizers,
            TransactionManager transactionManager) {
        TransactionAttributeSource transactionAttributeSource = NameMatchTransactionAttributeSourceBuilder
                .newBuilder()
                .customizers(customizers.orderedStream().iterator())
                .build();
        return new TransactionInterceptor(transactionManager, transactionAttributeSource);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.jdbc.tx", name = "enable-advisor", havingValue = "true",
            matchIfMissing = true)
    @ConditionalOnBean(value = TransactionInterceptor.class, name = "pajamasTransactionInterceptor")
    @Bean
    public Advisor pajamasTxAdvisor(@Qualifier("pajamasTransactionInterceptor") TransactionInterceptor advice) {
        String expression = this.properties.getTx().getAspectjExpression();
        if (StringUtils.isBlank(expression)) {
            expression = "execution (* " + this.environment.getProperty(PajamasPropertyNames.BASE_PACKAGE_APP) +
                    "..services.*Service.*(..)) && !@annotation(io.github.rehyouka.jdbc.api.WithoutTx) && " +
                    "@within(org.springframework.stereotype.Service)";
        }
        return AspectJAdvisorBuilder.newBuilder()
                .pointcut(expression)
                .advice(advice)
                .build();
    }
}
