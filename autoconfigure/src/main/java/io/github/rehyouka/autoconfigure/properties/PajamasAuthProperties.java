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

import io.github.rehyouka.auth.configure.Endpoint;
import io.github.rehyouka.auth.authenticate.PasswordEncoderEntry;
import io.github.rehyouka.kv.configure.CachingCodecs;
import lombok.Data;

/**
 * @author william
 * @since 2026/2/4
 */
@ConfigurationProperties(prefix = "io.github.rehyouka.auth")
@Data
public class PajamasAuthProperties {
    private UsernamePassword usernamePassword = new UsernamePassword();
    private Token token = new Token();
    private Default def = new Default();

    @Data
    public static class UsernamePassword {
        private String uri = "/sign-in";
        private String passwordDefaultEncodingId = PasswordEncoderEntry.BCRYPT.getId();
        private String passwordDefaultDecodingId = PasswordEncoderEntry.NOOP.getId();
        private Boolean eraseCredentialsAfterAuthentication = true;
    }

    @Data
    public static class Token {
        private String headerName = "X-Pajamas-Auth-Token";
        private String issuer;
        private String secretKey = "IO_GITHUB_REHYOUKA_AUTH_PAJAMAS_SECRET_KEY";
        /**
         * by default, 30 minus (time unit is second)
         */
        @DurationUnit(ChronoUnit.SECONDS)
        private Duration ttl = Duration.ofSeconds(30 * 60);
        private Boolean eraseCredentialsAfterAuthentication = true;
        private Caching caching = new Caching();
    }

    @Data
    public static class Default {
        private Uris uris;
        private List<Endpoint> endpoints;
    }

    @Data
    public static class Uris {
        private String signUp = "/sign-up";
        private String favicon = "/favicon.ico";
    }

    /**
     * Doing so will keep the prompts in the configuration file in effect in the IDE
     */
    public static class Caching extends io.github.rehyouka.kv.configure.Caching {
        public Caching() {
            this.setNamespace("pajamas:auth");
            this.setCodec(CachingCodecs.JSON);
        }
    }
}
