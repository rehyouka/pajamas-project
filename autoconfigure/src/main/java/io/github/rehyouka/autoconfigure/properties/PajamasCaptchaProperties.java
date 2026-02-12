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

package io.github.rehyouka.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;

import io.github.rehyouka.captcha.utils.KaptchaProperties;
import lombok.Data;

/**
 * @author william
 * @since 2025/9/10
 */
@ConfigurationProperties(prefix = "io.github.rehyouka.captcha")
@Data
public class PajamasCaptchaProperties {
    private boolean enabled = false;
    private boolean enableServlet = true;
    private String headerName = "Pajamas-Captcha-ID";
    private String sessionName = "PAJAMAS-CAPTCHA-ENTRY";
    /**
     * @see ServletRegistrationBean#getUrlMappings()
     */
    private String endpoint = "/captcha";
    private boolean retryable = true;
    private Kaptcha kaptcha = new Kaptcha();

    /**
     * @see com.google.code.kaptcha.Constants
     */
    public static class Kaptcha extends KaptchaProperties {
    }
}
