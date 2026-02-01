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

import org.springframework.http.HttpStatus;

import java.util.Objects;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/12
 */
public class DelegateHttpRuntimeException extends AbstractHttpRuntimeException {
    public DelegateHttpRuntimeException(@Nullable Integer code, @Nonnull Throwable cause) {
        super(code, Objects.requireNonNull(cause).getMessage(), cause);
    }

    public DelegateHttpRuntimeException(@Nullable HttpStatus httpStatus, @Nonnull Throwable cause) {
        super(httpStatus, Objects.requireNonNull(cause).getMessage(), cause);
    }

    public DelegateHttpRuntimeException(@Nonnull Throwable cause) {
        super(Objects.requireNonNull(cause).getMessage(), cause);
    }
}
