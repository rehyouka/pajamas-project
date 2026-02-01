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

package io.github.rehyouka.mvc.ex;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/2
 */
public class HttpThrowableHandlingException extends ResponseStatusException {
    public HttpThrowableHandlingException(@Nullable Throwable cause, @Nullable String reason) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, reason, cause);
    }

    public HttpThrowableHandlingException(@Nullable Throwable cause) {
        this(cause, null);
    }

    public HttpThrowableHandlingException(@Nullable String reason) {
        this(null, reason);
    }
}
