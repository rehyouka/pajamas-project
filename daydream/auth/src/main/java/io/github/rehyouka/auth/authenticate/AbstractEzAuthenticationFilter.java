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

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.Assert;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import io.github.rehyouka.pillow.ex.DelegateHttpRuntimeException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2026/2/25
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractEzAuthenticationFilter<T extends Authentication> extends OncePerRequestFilter {
    private final AuthenticationEventPublisher eventPublisher;
    private final Boolean eraseCredentialsAfterAuthentication;
    private final Class<T> classSupportOnly;
    private final boolean fastBack;

    @PostConstruct
    private void asserts() {
        Assert.notNull(this.eventPublisher, "eventPublisher must be not null");
        Assert.notNull(this.eraseCredentialsAfterAuthentication,
                "eraseCredentialsAfterAuthentication must be not null");
        Assert.notNull(this.classSupportOnly, "classSupportOnly must be not null");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            T unauthenticated = this.convert(request);
            T authenticated = this.authenticate(unauthenticated);
            SecurityContextHolder.getContextHolderStrategy().getContext().setAuthentication(authenticated);
            this.onSuccess(request, response, authenticated);
        } catch (AuthenticationException ae) {
            this.onError(request, response, ae);
            throw new DelegateHttpRuntimeException(HttpStatus.UNAUTHORIZED, ae);
        }
        if (!this.fastBack) {
            filterChain.doFilter(request, response);
        }
    }

    @Nonnull
    protected abstract T convert(@Nonnull HttpServletRequest request);

    @Nonnull
    protected abstract T doAuthenticate(@Nonnull T unauthenticated);

    @Nonnull
    protected T authenticate(@Nonnull T unauthenticated) {
        if (!this.classSupportOnly.isAssignableFrom(unauthenticated.getClass())) {
            throw new AuthenticationServiceException("Unsupported Authentication type: " +
                    unauthenticated.getClass().getName() + "; expected Authentication type: " +
                    this.classSupportOnly.getName());
        }
        try {
            T authenticated = this.doAuthenticate(this.classSupportOnly.cast(unauthenticated));
            this.copyDetails(unauthenticated, authenticated);
            if (this.eraseCredentialsAfterAuthentication && authenticated instanceof CredentialsContainer) {
                ((CredentialsContainer) authenticated).eraseCredentials();
            }
            this.eventPublisher.publishAuthenticationSuccess(authenticated);
            return authenticated;
        } catch (AuthenticationException ae) {
            this.eventPublisher.publishAuthenticationFailure(ae, unauthenticated);
            throw ae;
        }
    }

    protected void onSuccess(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response,
                             @Nonnull T authenticated) {
        log.debug("AbstractPajamasAuthenticationFilter[{}] onSuccess() authenticated:[{}]", this.getFilterName(),
                authenticated);
    }

    protected void onError(@Nonnull HttpServletRequest request, @Nonnull HttpServletResponse response,
                           @Nonnull AuthenticationException ae) {
        log.debug("AbstractPajamasAuthenticationFilter[{}] onError()", this.getFilterName(), ae);
    }

    private void copyDetails(T source, T dest) {
        if ((dest instanceof AbstractAuthenticationToken token) && (dest.getDetails() == null)) {
            token.setDetails(source.getDetails());
        }
    }

}
