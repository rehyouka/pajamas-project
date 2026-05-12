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

package io.github.rehyouka.mvc.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @author william
 * @since 2026/3/14
 */
public interface HttpThrowableHandler {
    /**
     * @param request  request
     * @param response response
     * @param ex       ex
     * @return boolean handled
     * @author william
     * @since 2026/3/14
     */
    boolean handle(HttpServletRequest request, HttpServletResponse response, Exception ex);
}
