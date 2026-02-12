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

import org.springframework.beans.factory.InitializingBean;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.util.Assert;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/2/11
 */
@RequiredArgsConstructor
public abstract class AbstractEzAuthenticationManager<T extends Authentication> implements AuthenticationManager
        , InitializingBean {
    private final AuthenticationEventPublisher eventPublisher;
    private final Boolean eraseCredentialsAfterAuthentication;
    private final Class<T> classSupportOnly;

    @Override
    public void afterPropertiesSet() throws Exception {
        Assert.notNull(this.eventPublisher, "eventPublisher must be not null");
        Assert.notNull(this.eraseCredentialsAfterAuthentication,
                "eraseCredentialsAfterAuthentication must be not null");
        Assert.notNull(this.classSupportOnly, "classSupportOnly must be not null");
    }

    @Override
    public Authentication authenticate(Authentication unauthenticated) throws AuthenticationException {
        if (unauthenticated == null) {
            throw new IllegalArgumentException("unauthenticated must be not null");
        }
        if (!this.classSupportOnly.isAssignableFrom(unauthenticated.getClass())) {
            throw new AuthenticationServiceException("Unsupported Authentication type: " +
                    unauthenticated.getClass().getName() + "; expected Authentication type: " +
                    this.classSupportOnly.getName());
        }
        try {
            Authentication authenticated = this.doAuthenticate(this.classSupportOnly.cast(unauthenticated));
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

    @Nonnull
    protected abstract Authentication doAuthenticate(@Nonnull T unauthenticated);

    private void copyDetails(Authentication source, Authentication dest) {
        if ((dest instanceof AbstractAuthenticationToken token) && (dest.getDetails() == null)) {
            token.setDetails(source.getDetails());
        }
    }
}
