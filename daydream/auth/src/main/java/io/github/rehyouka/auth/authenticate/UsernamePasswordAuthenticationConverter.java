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
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;

import java.io.IOException;
import java.io.InputStream;

import io.github.rehyouka.pillow.utils.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;

/**
 * @author william
 * @since 2026/2/11
 */
public class UsernamePasswordAuthenticationConverter implements AuthenticationConverter {
    @Override
    public Authentication convert(HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }
        if (StringUtils.contains(MediaType.APPLICATION_JSON_VALUE, request.getContentType())) {
            throw new AuthenticationServiceException("Content-Type must be " + MediaType.APPLICATION_JSON_VALUE);
        }

        Payload payload = null;
        try (InputStream is = request.getInputStream()) {
            payload = JsonUtil.objectify(is, Payload.class);
        } catch (IOException ioe) {
            throw new AuthenticationServiceException("fail to serialize Payload");
        }

        if (payload == null) {
            throw new AuthenticationServiceException("payload is required");
        }
        if (StringUtils.isBlank(payload.getUsername())) {
            throw new AuthenticationServiceException("username is required");
        }
        if (StringUtils.isBlank(payload.getPassword())) {
            throw new AuthenticationServiceException("password is required");
        }

        return UsernamePasswordAuthenticationToken.unauthenticated(payload.getUsername(), payload.getPassword());
    }

    @Data
    private static class Payload {
        private String username;
        private String password;
    }
}
