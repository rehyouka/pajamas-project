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

import lombok.Data;

/**
 * @author william
 * @since 2025/2/22
 */
@ConfigurationProperties(prefix = "io.github.rehyouka.mvc")
@Data
public class PajamasMvcProperties {
    private boolean enabled = true;
    private Serialize serialization = new Serialize();
    private Validation validation = new Validation();
    private Error error = new Error();

    @Data
    public static class Serialize {
        private boolean enableDeSensitive = true;
    }

    @Data
    public static class Validation {
        private boolean enableAdvice = true;
        private boolean enableAdvisor = true;
        private String aspectjExpression;
    }

    @Data
    public static class Error {
        private boolean enableHandler = true;
        private boolean enableResolver = true;
        private boolean enableFilter = false;
        private String defaultMessage = "oops...contact to admin, plz.";
    }
}
