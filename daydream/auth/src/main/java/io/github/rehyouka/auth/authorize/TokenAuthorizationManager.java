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

package io.github.rehyouka.auth.authorize;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.List;
import java.util.function.Supplier;

import io.github.rehyouka.auth.api.PajamasUserDetails;
import io.github.rehyouka.auth.authenticate.PajamasTokenAuthentication;
import io.github.rehyouka.auth.entities.EndpointEntity;
import io.github.rehyouka.auth.utils.MatcherUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author william
 * @since 2024/12/29
 */
public class TokenAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {
    @Override
    public AuthorizationDecision check(Supplier<Authentication> authenticationSupplier,
                                       RequestAuthorizationContext authorizationContext) {
        Authentication authentication = authenticationSupplier.get();
        PajamasUserDetails userDetails = obtainsUserDetails(authentication);
        boolean matched = false;
        List<EndpointEntity> entities = userDetails.getEndpointEntities();
        if (CollectionUtils.isNotEmpty(entities)) {
            HttpServletRequest request = authorizationContext.getRequest();
            matched = entities
                    .stream()
                    .map(MatcherUtil::ofEndpointEntity)
                    .anyMatch(match -> match.matches(request));
        }
        return new AuthorizationDecision(matched);
    }

    private static PajamasUserDetails obtainsUserDetails(Authentication authentication) {
        if (!(authentication instanceof PajamasTokenAuthentication pajamasTokenAuthentication)) {
            throw new AuthorizationServiceException("authorization type not supported.");
        }
        if (!authentication.isAuthenticated()) {
            throw new AuthorizationServiceException("unauthenticated.");
        }
        PajamasUserDetails userDetails = pajamasTokenAuthentication.getUserDetails();
        if (userDetails == null) {
            throw new AuthorizationServiceException("user-details not found.");
        }
        return userDetails;
    }
}
