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

package io.github.rehyouka.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * @author william
 * @since 2025/4/16
 */
@ConfigurationProperties(prefix = "io.github.rehyouka.ctx")
@Data
public class PajamasCtxProperties {
    private boolean enabled = true;
    private boolean enableSelfProxyInjector = true;
    private PropertyMonitoring propertyMonitoring = new PropertyMonitoring();

    @Data
    public static class PropertyMonitoring {
        private boolean enabled = false;
        private List<Property> properties = new ArrayList<>();

        @Data
        public static class Property {
            private String propertyPath;
            private List<String> beanNames;
            private Boolean skipInitialLoading = true;
        }
    }
}
