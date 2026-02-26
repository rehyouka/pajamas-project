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

package io.github.rehyouka.mvc.err;

import org.springframework.core.Ordered;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import jakarta.annotation.Nullable;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author william
 * @since 2026/2/25
 */
public class HttpThrowableHandlerExceptionFilter extends OncePerRequestFilter implements Ordered {
    private final Support delegate;

    public HttpThrowableHandlerExceptionFilter(@Nullable String defaultMessage) {
        this.delegate = new Support(defaultMessage);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            this.delegate.handle(request, response, ex);
        }
    }

    @Override
    public int getOrder() {
        return this.delegate.getOrder();
    }

    private static class Support extends AbstractHttpThrowableHandlerSupport {
        private Support(@Nullable String defaultMessage) {
            super(defaultMessage);
        }
    }
}
