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

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.Collections;

import io.github.rehyouka.auth.api.PajamasUserDetails;
import lombok.Getter;

/**
 * @author william
 * @since 2026/2/11
 */
@Getter
public class PajamasTokenAuthentication extends AbstractAuthenticationToken {
    private final Object principal;
    private final Object credentials;
    private final PajamasUserDetails userDetails;

    private PajamasTokenAuthentication(String encrypt, String decrypt, PajamasUserDetails userDetails) {
        super(userDetails != null ? userDetails.getAuthorities() : Collections.emptyList());
        this.principal = encrypt;
        this.credentials = decrypt;
        this.userDetails = userDetails;
    }


    public static PajamasTokenAuthentication unauthenticated(String encrypt, String decrypt) {
        PajamasTokenAuthentication authentication = new PajamasTokenAuthentication(encrypt, decrypt, null);
        authentication.setAuthenticated(false);
        return authentication;
    }

    public static PajamasTokenAuthentication authenticated(String encrypt, String decrypt,
                                                           PajamasUserDetails userDetails) {
        PajamasTokenAuthentication authentication = new PajamasTokenAuthentication(encrypt, decrypt, userDetails);
        authentication.setAuthenticated(true);
        return authentication;
    }

    public static PajamasTokenAuthentication authenticated(PajamasTokenAuthentication unauthenticated,
                                                           PajamasUserDetails userDetails) {
        return authenticated(unauthenticated.getPrincipal().toString(), unauthenticated.getCredentials().toString(),
                userDetails);
    }
}
