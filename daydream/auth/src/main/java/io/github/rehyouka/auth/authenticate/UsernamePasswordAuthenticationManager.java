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

package io.github.rehyouka.auth.authenticate;

import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import io.github.rehyouka.auth.repos.UserDetailsRepo;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2026/2/11
 */
public class UsernamePasswordAuthenticationManager extends AbstractEzAuthenticationManager<UsernamePasswordAuthenticationToken> {
    private final DaoAuthenticationProvider provider;

    public UsernamePasswordAuthenticationManager(AuthenticationEventPublisher eventPublisher,
                                                 Boolean eraseCredentialsAfterAuthentication,
                                                 UserDetailsRepo repo,
                                                 PasswordEncoder passwordEncoder) {
        super(eventPublisher, eraseCredentialsAfterAuthentication, UsernamePasswordAuthenticationToken.class);
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(new UsernameBasedUserDetailsService(repo));
        provider.setPasswordEncoder(passwordEncoder);
        this.provider = provider;
    }

    @Nonnull
    @Override
    protected Authentication doAuthenticate(@Nonnull UsernamePasswordAuthenticationToken unauthenticated) {
        return this.provider.authenticate(unauthenticated);
    }
}
