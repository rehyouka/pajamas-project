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

import org.apache.commons.lang3.ObjectUtils;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.annotation.ResponseStatusExceptionResolver;

import io.github.rehyouka.mvc.api.HttpThrowableHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2025/2/18
 */
@RequiredArgsConstructor
public class HttpThrowableHandlerExceptionResolver implements HandlerExceptionResolver, Ordered {
    private final HttpThrowableHandler handler;
    private final Integer order;

    /**
     * @param request  request
     * @param response response
     * @param handler  handler
     * @param ex       ex
     * @return org.springframework.web.servlet.ModelAndView
     * @author william
     * @see ResponseStatusExceptionResolver
     * @since 2025/2/19
     */
    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response, Object handler,
                                         Exception ex) {
        if (!this.handler.handle(request, response, ex)) {
            // to next resolver
            return null;
        }
        return new ModelAndView();
    }

    @Override
    public int getOrder() {
        return ObjectUtils.firstNonNull(this.order, Ordered.HIGHEST_PRECEDENCE);
    }
}
