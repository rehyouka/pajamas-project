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

package io.github.rehyouka.pillow.ex;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import io.github.rehyouka.pillow.api.HttpThrowable;
import io.github.rehyouka.pillow.utils.FunctionUtil;
import jakarta.annotation.Nullable;
import lombok.Getter;

/**
 * @author william
 * @since 2025/3/10
 */
@Getter
public abstract class AbstractHttpRuntimeException extends RuntimeException implements HttpThrowable {
    private final Integer code;

    protected AbstractHttpRuntimeException(@Nullable Integer code, @Nullable String message,
                                           @Nullable Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    protected AbstractHttpRuntimeException(@Nullable HttpStatus httpStatus, @Nullable String message,
                                           @Nullable Throwable cause) {
        this(
                FunctionUtil.applyIfNonnull(httpStatus, HttpStatus::value),
                StringUtils.firstNonBlank(message, FunctionUtil.applyIfNonnull(httpStatus,
                        HttpStatus::getReasonPhrase)),
                cause
        );
    }

    protected AbstractHttpRuntimeException(@Nullable HttpStatus httpStatus, @Nullable String message) {
        this(httpStatus, message, null);
    }

    protected AbstractHttpRuntimeException(@Nullable HttpStatus httpStatus, @Nullable Throwable cause) {
        this(httpStatus, null, cause);
    }

    protected AbstractHttpRuntimeException(@Nullable String message, @Nullable Throwable cause) {
        this((Integer) null, message, cause);
    }

    protected AbstractHttpRuntimeException(@Nullable String message) {
        this(message, null);
    }

    protected AbstractHttpRuntimeException(@Nullable Throwable cause) {
        this((String) null, cause);
    }

    protected AbstractHttpRuntimeException() {
        this((String) null, null);
    }
}
