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

import com.fasterxml.jackson.databind.ObjectMapper;

import org.aopalliance.aop.Advice;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.Advisor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.expression.EvaluationContext;

import java.util.List;

import io.github.rehyouka.autoconfigure.bootstrap.PajamasPropertyNames;
import io.github.rehyouka.autoconfigure.properties.PajamasStrTmplProperties;
import io.github.rehyouka.ctx.aop.AspectJAdvisorBuilder;
import io.github.rehyouka.pillow.el.EvaluationContextBuilder;
import io.github.rehyouka.strtmpl.annotation.StringBindingMethodAdvice;
import io.github.rehyouka.strtmpl.api.StringTemplate;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import io.github.rehyouka.strtmpl.contexts.CurrentContext;
import io.github.rehyouka.strtmpl.contexts.PropertyContext;
import io.github.rehyouka.strtmpl.contexts.SpELContext;
import io.github.rehyouka.strtmpl.formatFactories.JsonFormatFactory;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/3/25
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.str-tmpl", name = "enabled", havingValue = "true",
        matchIfMissing = true)
@ConditionalOnClass(StringTemplate.class)
@EnableConfigurationProperties(PajamasStrTmplProperties.class)
@RequiredArgsConstructor
public class PajamasStrTmplAutoConfiguration {
    private final PajamasStrTmplProperties properties;
    private final Environment environment;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.str-tmpl.factory", name = "enable-customizer",
            havingValue = "true", matchIfMissing = true)
    @Bean
    public StringTemplateFactory.Customizer pajamasStringTemplateFactoryCustomizer(ObjectProvider<EvaluationContextBuilder.Customizer> customizers,
                                                                                   @Autowired(required = false) ObjectMapper objectMapper) {
        return factory -> {
            EvaluationContext evaluationContext = EvaluationContextBuilder
                    .newBuilder()
                    .customizers(customizers.orderedStream().iterator())
                    .build();
            factory.getPresetContexts().addAll(List.of(
                    new CurrentContext(),
                    new PropertyContext(this.environment),
                    new SpELContext(evaluationContext)
            ));
            factory.registerFormatFactory(new JsonFormatFactory(objectMapper));
        };
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.str-tmpl.factory", name = "enabled", havingValue =
            "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public StringTemplateFactory pajamasStringTemplateFactory(ObjectProvider<StringTemplateFactory.Customizer> customizers) {
        StringTemplateFactory factory = new StringTemplateFactory();
        customizers.forEach(customizer -> customizer.customize(factory));
        return factory;
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.str-tmpl.binding", name = "enable-advice",
            havingValue = "true", matchIfMissing = true)
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @Bean("pajamasStringBindingMethodAdvice")
    public Advice pajamasStringBindingMethodAdvice(@Autowired(required = false) StringTemplateFactory factory) {
        return new StringBindingMethodAdvice(factory);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.str-tmpl.binding", name = "enable-advisor",
            havingValue = "true", matchIfMissing = true)
    @ConditionalOnBean(value = Advice.class, name = "pajamasStringBindingMethodAdvice")
    @Bean
    public Advisor pajamasStringBindingMethodAdvisor(@Qualifier("pajamasStringBindingMethodAdvice") Advice advice) {
        String expression = this.properties.getBinding().getAspectjExpression();
        if (StringUtils.isBlank(expression)) {
            expression = "execution (* " + this.environment.getProperty(PajamasPropertyNames.BASE_PACKAGE_APP) +
                    "..services.*Service.*(..)) && @within(org.springframework.stereotype.Service) && @annotation(" +
                    "io.github.rehyouka.strtmpl.annotation.StringTemplate) && args(io.github.rehyouka.strtmpl" +
                    ".annotation.StringBinding, ..)";
        }
        return AspectJAdvisorBuilder
                .newBuilder()
                .pointcut(expression)
                .advice(advice)
                .build();
    }
}