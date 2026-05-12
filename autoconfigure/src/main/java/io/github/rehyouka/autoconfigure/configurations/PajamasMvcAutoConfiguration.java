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
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.github.rehyouka.autoconfigure.bootstrap.PajamasPropertyNames;
import io.github.rehyouka.autoconfigure.properties.PajamasMvcProperties;
import io.github.rehyouka.ctx.aop.AspectJAdvisorBuilder;
import io.github.rehyouka.mvc.api.HttpThrowableHandler;
import io.github.rehyouka.mvc.api.PajamasValidated;
import io.github.rehyouka.mvc.err.DefaultHttpThrowableHandler;
import io.github.rehyouka.mvc.err.HttpThrowableHandlerExceptionFilter;
import io.github.rehyouka.mvc.err.HttpThrowableHandlerExceptionResolver;
import io.github.rehyouka.mvc.validation.PajamasValidatedAdvice;
import io.github.rehyouka.pillow.x.DeSensitiveModule;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/2/22
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.mvc", name = "enabled", havingValue = "true", matchIfMissing =
        true)
@ConditionalOnClass(PajamasValidated.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(PajamasMvcProperties.class)
@RequiredArgsConstructor
public class PajamasMvcAutoConfiguration implements WebMvcConfigurer {
    private final PajamasMvcProperties properties;
    private final Environment environment;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.serialize", name = "enable-deSensitive",
            havingValue = "true", matchIfMissing = true)
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer pajamasWebJackson2ObjectMapperBuilderCustomizer() {
        return builder -> builder.modules(modules -> modules.add(new DeSensitiveModule()));
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.validation", name = "enable-advice", havingValue = "true"
            , matchIfMissing = true)
    @Bean
    public Advice pajamasMethodValidationAdvice() {
        return new PajamasValidatedAdvice();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.validation", name = "enable-advisor", havingValue = "true"
            , matchIfMissing = true)
    @Bean
    public Advisor pajamasMethodValidationAdvisor(@Qualifier("pajamasMethodValidationAdvice") Advice advice) {
        String expression = this.properties.getValidation().getAspectjExpression();
        if (StringUtils.isBlank(expression)) {
            expression = "execution (* " + this.environment.getProperty(PajamasPropertyNames.BASE_PACKAGE_APP) +
                    "..controllers.*Controller.*(..))";
        }
        return AspectJAdvisorBuilder
                .newBuilder()
                .pointcut(expression)
                .advice(advice)
                .build();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.error", name = "enable-handler", havingValue = "true",
            matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public HttpThrowableHandler pajamasHttpThrowableHandler() {
        PajamasMvcProperties.Error properties = this.properties.getError();
        return new DefaultHttpThrowableHandler(properties.getDefaultMessage());
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.error", name = "enable-resolver", havingValue = "true",
            matchIfMissing = true)
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @Bean
    public HandlerExceptionResolver pajamasHandlerExceptionResolver(HttpThrowableHandler handler) {
        return new HttpThrowableHandlerExceptionResolver(handler);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.mvc.error", name = "enable-filter", havingValue = "true")
    @Bean
    public FilterRegistrationBean<HttpThrowableHandlerExceptionFilter> pajamasHttpThrowableHandlerExceptionFilter(HttpThrowableHandler handler) {
        HttpThrowableHandlerExceptionFilter filter = new HttpThrowableHandlerExceptionFilter(handler);
        FilterRegistrationBean<HttpThrowableHandlerExceptionFilter> filterBean = new FilterRegistrationBean<>();
        filterBean.setFilter(filter);
        filterBean.setName(filterBean.getClass().getSimpleName());
        filterBean.addUrlPatterns("/*");
        filterBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return filterBean;
    }
}
