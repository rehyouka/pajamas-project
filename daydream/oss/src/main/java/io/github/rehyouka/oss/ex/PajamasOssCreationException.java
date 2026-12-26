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

package io.github.rehyouka.oss.ex;

import org.springframework.http.HttpStatus;

import io.github.rehyouka.pillow.ex.AbstractHttpCheckException;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2026/12/24
 */
public class PajamasOssCreationException extends AbstractHttpCheckException {
    public PajamasOssCreationException(@Nullable HttpStatus httpStatus, @Nullable String message, @Nullable Throwable cause) {
        super(httpStatus, message, cause);
    }

    public PajamasOssCreationException(@Nullable HttpStatus httpStatus, @Nullable String message) {
        super(httpStatus, message);
    }
}
