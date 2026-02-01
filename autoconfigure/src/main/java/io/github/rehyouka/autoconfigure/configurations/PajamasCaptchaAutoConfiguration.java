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

import com.google.code.kaptcha.util.Config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;

import io.github.rehyouka.autoconfigure.properties.PajamasCaptchaProperties;
import io.github.rehyouka.captcha.api.CaptchaEndpointSupport;
import io.github.rehyouka.captcha.mvc.AbstractCaptchaHandlerFunctions;
import io.github.rehyouka.captcha.mvc.CaptchaServlet;
import io.github.rehyouka.captcha.mvc.SessionCaptchaHandlerFunctions;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/9/10
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.captcha", name = "enabled", havingValue = "true")
@ConditionalOnClass(CaptchaEndpointSupport.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(PajamasCaptchaProperties.class)
@RequiredArgsConstructor
public class PajamasCaptchaAutoConfiguration {
    private final PajamasCaptchaProperties properties;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.captcha", name = "enable-servlet", havingValue = "true",
            matchIfMissing = true)
    @Bean
    public ServletRegistrationBean<CaptchaServlet> pajamasCaptchaServlet() {
        Config config = this.properties.getKaptcha().toConfig();
        AbstractCaptchaHandlerFunctions handlerFunctions = new SessionCaptchaHandlerFunctions(
                config.getProducerImpl(),
                this.properties.getHeaderName(),
                this.properties.isRetryable(),
                this.properties.getSessionName()
        );
        CaptchaServlet servlet = new CaptchaServlet(handlerFunctions);
        return new ServletRegistrationBean<>(servlet, this.properties.getEndpoint());
    }
}
