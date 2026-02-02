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
import org.springframework.boot.convert.DurationUnit;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

import io.github.rehyouka.jdbc.configure.H2DataSourceBuilder;
import io.github.rehyouka.jdbc.tx.RuleBasedTransactionAttributeConfig;
import lombok.Data;


@ConfigurationProperties(prefix = "io.github.rehyouka.jdbc")
@Data
public class PajamasJdbcProperties {
    private boolean enabled = true;
    private DataSource dataSource = new DataSource();
    private Jpa jpa = new Jpa();
    private Tx tx = new Tx();

    @Data
    public static class DataSource {
        private boolean enableH2 = true;
        /**
         * by default, jdbc:h2:file:~/${spring.application.name};MODE=MYSQL
         */
        private String jdbcUrl;
        private String username = "pajamas";
        private String password = "pajamas";
        @DurationUnit(ChronoUnit.MILLIS)
        private Duration connectionTimeout = H2DataSourceBuilder.CONNECTION_TIMEOUT_DURATION;
        @DurationUnit(ChronoUnit.MILLIS)
        private Duration idleTimeout = H2DataSourceBuilder.IDLE_TIMEOUT_DURATION;
        private Integer maxPoolSize = H2DataSourceBuilder.MAX_POOL_SIZE;
    }

    @Data
    public static class Jpa {
        private boolean enableUserAuditorAware = true;
        private Long defaultUserId = 0L;
    }

    @Data
    public static class Tx {
        private String aspectjExpression;
        private boolean enableAdvice = true;
        private boolean enableAdvisor = true;
        private boolean enableDefaultCustomizer = true;
        private boolean enableConfigurableCustomizer = false;
        private List<RuleBasedTransactionAttributeConfig> configs;
    }
}
