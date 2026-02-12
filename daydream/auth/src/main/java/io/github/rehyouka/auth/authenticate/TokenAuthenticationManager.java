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

import org.redisson.api.RLocalCachedMap;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import io.github.rehyouka.auth.api.PajamasUserDetails;
import io.github.rehyouka.auth.entities.UserDetailsEntity;
import io.github.rehyouka.auth.repos.UserDetailsRepo;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2026/2/11
 */
@Slf4j
public class TokenAuthenticationManager extends AbstractEzAuthenticationManager<PajamasTokenAuthentication> {
    private final UserDetailsRepo repo;
    private final RLocalCachedMap<Long, UserDetails> cachedMap;

    public TokenAuthenticationManager(AuthenticationEventPublisher eventPublisher,
                                      Boolean eraseCredentialsAfterAuthentication, UserDetailsRepo repo,
                                      RLocalCachedMap<Long, UserDetails> cachedMap) {
        super(eventPublisher, eraseCredentialsAfterAuthentication, PajamasTokenAuthentication.class);
        this.repo = repo;
        this.cachedMap = cachedMap;
    }

    @Nonnull
    @Override
    protected Authentication doAuthenticate(@Nonnull PajamasTokenAuthentication unauthenticated) {
        Long userId = null;
        try {
            userId = Long.valueOf((String) unauthenticated.getCredentials());
        } catch (ClassCastException | NumberFormatException ex) {
            throw new AuthenticationServiceException("Invalid format for credentials of PajamasTokenAuthentication",
                    ex);
        }

        UserDetails userDetails = this.cachedMap.get(userId);
        log.trace("TokenAuthenticationManager.doAuthenticate(unauthenticated=[{}]) cached userDetails=[{}]",
                unauthenticated, userDetails);
        if (userDetails instanceof PajamasUserDetails) {
            return PajamasTokenAuthentication.authenticated(unauthenticated, (PajamasUserDetails) userDetails);
        }

        Optional<UserDetailsEntity> optionalEntity = this.repo.findById(userId);
        log.trace("TokenAuthenticationManager.doAuthenticate(unauthenticated=[{}]) entity=[{}]", unauthenticated,
                optionalEntity);
        if (optionalEntity.isEmpty()) {
            throw new AuthenticationServiceException("PajamasTokenAuthentication.credentials[" + userId + "] not " +
                    "found in repo");
        }
        UserDetailsEntity entity = optionalEntity.get();

        PajamasUserDetails pajamasUserDetails = PajamasUserDetails.ofEntity(entity);
        log.trace("TokenAuthenticationManager.doAuthenticate(unauthenticated=[{}]) pajamasUserDetails=[{}]",
                unauthenticated, pajamasUserDetails);
        if (pajamasUserDetails == null) {
            throw new AuthenticationServiceException("Cannot convert UserDetailsEntity[" + entity + "] to " +
                    "PajamasUserDetails");
        }

        this.cachedMap.put(userId, pajamasUserDetails);
        log.debug("TokenAuthenticationManager.doAuthenticate(unauthenticated=[{}])  cached.", unauthenticated);
        return PajamasTokenAuthentication.authenticated(unauthenticated, pajamasUserDetails);
    }
}
