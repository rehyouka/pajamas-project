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

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;

import io.github.rehyouka.auth.token.AbstractTokenManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/2/11
 */
@RequiredArgsConstructor
public class TokenAuthenticationConverter implements AuthenticationConverter {
    private final String headerName;
    private final AbstractTokenManager tokenManager;
    @Override
    public Authentication convert(HttpServletRequest request) {
        String encrypt = request.getHeader(this.headerName);
        if (StringUtils.isNotBlank(encrypt)) {
            String decrypt = this.tokenManager.decrypt(encrypt);
            return new PreAuthenticatedAuthenticationToken(encrypt, decrypt);
        }
        return null;
    }
}
