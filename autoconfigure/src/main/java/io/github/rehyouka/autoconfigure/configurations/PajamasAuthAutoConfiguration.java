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
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RLocalCachedMap;
import org.redisson.api.RedissonClient;
import org.redisson.api.options.LocalCachedMapOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.savedrequest.NullRequestCache;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.rehyouka.auth.api.PajamasUserDetails;
import io.github.rehyouka.auth.authenticate.LoggingAuthenticationEventPublisher;
import io.github.rehyouka.auth.authenticate.PasswordEncoderEntry;
import io.github.rehyouka.auth.authenticate.TokenAuthenticationConverter;
import io.github.rehyouka.auth.authenticate.TokenAuthenticationManager;
import io.github.rehyouka.auth.authenticate.UsernamePasswordAuthenticationConverter;
import io.github.rehyouka.auth.authenticate.UsernamePasswordAuthenticationManager;
import io.github.rehyouka.auth.authenticate.UsernamePasswordAuthenticationSuccessHandler;
import io.github.rehyouka.auth.authorize.TokenAuthorizationManager;
import io.github.rehyouka.auth.configure.Endpoint;
import io.github.rehyouka.auth.repos.UserDetailsRepo;
import io.github.rehyouka.auth.token.AbstractTokenManager;
import io.github.rehyouka.auth.token.JJWTTokenManager;
import io.github.rehyouka.auth.utils.MatcherUtil;
import io.github.rehyouka.autoconfigure.properties.PajamasAuthProperties;
import io.github.rehyouka.kv.configure.LocalCachedMapParamsHelper;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/2/4
 */
@ConditionalOnProperty(prefix = "io.github.rehyouka.auth", name = "enabled", havingValue = "true")
@ConditionalOnClass(PajamasUserDetails.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(PajamasAuthProperties.class)
@RequiredArgsConstructor
public class PajamasAuthAutoConfiguration {
    private final PajamasAuthProperties properties;

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.password-encoder", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public PasswordEncoder pajamasPasswordEncoder() {
        PajamasAuthProperties.UsernamePassword usernamePassword = this.properties.getUsernamePassword();
        PasswordEncoder decodingPasswordEncoder = null;
        Map<String, PasswordEncoder> encoders = new HashMap<>();
        for (PasswordEncoderEntry entry : PasswordEncoderEntry.values()) {
            encoders.put(entry.getId(), entry.getInstance());
            if (StringUtils.equals(usernamePassword.getPasswordDefaultDecodingId(), entry.getId())) {
                decodingPasswordEncoder = entry.getInstance();
            }
        }
        DelegatingPasswordEncoder passwordEncoder =
                new DelegatingPasswordEncoder(usernamePassword.getPasswordDefaultEncodingId(),
                        encoders);
        if (decodingPasswordEncoder != null) {
            passwordEncoder.setDefaultPasswordEncoderForMatches(decodingPasswordEncoder);
        }
        return passwordEncoder;
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.token-manager", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public AbstractTokenManager pajamasTokenManager(@Value("${spring.application.name}") String appName) {
        PajamasAuthProperties.Token token = this.properties.getToken();
        long ttl = token.getTtl().toMillis();
        String issuer = StringUtils.firstNonBlank(token.getIssuer(), appName);
        String secretKey = Base64.getEncoder().encodeToString(token.getSecretKey().getBytes(StandardCharsets.UTF_8));
        return new JJWTTokenManager(ttl, issuer, secretKey);
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.authorization-manager", name = "enabled", havingValue =
            "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public AuthorizationManager<RequestAuthorizationContext> pajamasAuthorizationManager() {
        return new TokenAuthorizationManager();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.authentication-event-publisher", name = "enabled",
            havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean
    @Bean
    public AuthenticationEventPublisher pajamasAuthenticationEventPublisher() {
        return new LoggingAuthenticationEventPublisher();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.security-filter-chain.username-password", name =
            "enabled", havingValue = "true", matchIfMissing = true)
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @Bean
    public SecurityFilterChain pajamasUsernamePasswordSecurityFilterChain(HttpSecurity httpSecurity,
                                                                          UserDetailsRepo repo,
                                                                          PasswordEncoder passwordEncoder,
                                                                          AbstractTokenManager tokenManager,
                                                                          AuthenticationEventPublisher eventPublisher) throws Exception {
        PajamasAuthProperties.UsernamePassword usernamePassword = this.properties.getUsernamePassword();
        String signInUri = usernamePassword.getUri();
        Boolean eraseCredentialsAfterAuthentication = usernamePassword.getEraseCredentialsAfterAuthentication();
        String headerName = this.properties.getToken().getHeaderName();
        AuthenticationManager authenticationManager =
                new UsernamePasswordAuthenticationManager(eventPublisher,
                        eraseCredentialsAfterAuthentication, repo, passwordEncoder);
        AuthenticationConverter authenticationConverter = new UsernamePasswordAuthenticationConverter();
        AuthenticationSuccessHandler authenticationSuccessHandler =
                new UsernamePasswordAuthenticationSuccessHandler(tokenManager, headerName);
        AuthenticationFilter authenticationFilter = new AuthenticationFilter(authenticationManager,
                authenticationConverter);
        authenticationFilter.setSuccessHandler(authenticationSuccessHandler);

        RequestMatcher requestMatcher = MatcherUtil.of(HttpMethod.POST, signInUri);
        return httpSecurity
                .securityMatcher(requestMatcher)
                .requestCache(configurer -> configurer.requestCache(new NullRequestCache()))
                .securityContext(configurer -> configurer.securityContextRepository(new NullSecurityContextRepository()))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterAt(authenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(configurer -> configurer.requestMatchers(requestMatcher).permitAll())
                .build();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.security-filter-chain.token", name =
            "enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnBean(RedissonClient.class)
    @Bean
    public SecurityFilterChain pajamasTokenSecurityFilterChain(HttpSecurity httpSecurity,
                                                               AbstractTokenManager tokenManager,
                                                               UserDetailsRepo repo,
                                                               AuthorizationManager<RequestAuthorizationContext> authorizationManager,
                                                               AuthenticationEventPublisher eventPublisher,
                                                               RedissonClient client) throws Exception {
        PajamasAuthProperties.Token token = this.properties.getToken();
        PajamasAuthProperties.Caching caching = token.getCaching();

        LocalCachedMapOptions<Long, UserDetails> options = LocalCachedMapParamsHelper.fromCaching(caching);
        if (token.getTtl() != null) {
            options.timeToLive(token.getTtl()).maxIdle(token.getTtl());
        }
        RLocalCachedMap<Long, UserDetails> cachedMap = client.getLocalCachedMap(options);

        AuthenticationManager authenticationManager = new TokenAuthenticationManager(eventPublisher,
                token.getEraseCredentialsAfterAuthentication(), repo, cachedMap);
        AuthenticationConverter authenticationConverter = new TokenAuthenticationConverter(token.getHeaderName(),
                tokenManager);
        AuthenticationFilter authenticationFilter = new AuthenticationFilter(authenticationManager,
                authenticationConverter);

        return httpSecurity
                .requestCache(configurer -> configurer.requestCache(new NullRequestCache()))
                .securityContext(configurer -> configurer.securityContextRepository(new NullSecurityContextRepository()))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterAt(authenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(configurer -> configurer.anyRequest().access(authorizationManager))
                .build();
    }

    @ConditionalOnProperty(prefix = "io.github.rehyouka.auth.security-filter-chain.default", name =
            "enabled", havingValue = "true", matchIfMissing = true)
    @Bean
    public SecurityFilterChain pajamasDefaultSecurityFilterChain(HttpSecurity httpSecurity) throws Exception {
        PajamasAuthProperties.Default def = this.properties.getDef();
        PajamasAuthProperties.Uris uris = def.getUris();
        List<Endpoint> endpoints = def.getEndpoints();

        List<RequestMatcher> requestMatchers = new ArrayList<>();
        requestMatchers.add(MatcherUtil.of(HttpMethod.POST, uris.getSignUp()));
        requestMatchers.add(MatcherUtil.of(HttpMethod.GET, uris.getFavicon()));
        if (CollectionUtils.isNotEmpty(endpoints)) {
            endpoints
                    .stream()
                    .filter(Objects::nonNull)
                    .map(MatcherUtil::ofEndpoint)
                    .flatMap(List::stream)
                    .filter(Objects::nonNull)
                    .forEach(requestMatchers::add);
        }
        RequestMatcher[] matchersArray = requestMatchers.toArray(new RequestMatcher[0]);

        return httpSecurity
                .securityMatchers(configurer -> configurer.requestMatchers(matchersArray))
                .requestCache(configurer -> configurer.requestCache(new NullRequestCache()))
                .securityContext(configurer -> configurer.securityContextRepository(new NullSecurityContextRepository()))
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .anonymous(AbstractHttpConfigurer::disable)
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(configurer -> {
                    configurer
                            .requestMatchers(matchersArray).permitAll()
                            .anyRequest().denyAll();
                })
                .build();
    }
}
