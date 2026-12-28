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

package io.github.rehyouka.jdbc.ex;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import io.github.rehyouka.pillow.api.HttpThrowable;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2026/12/28
 */
public class EntityDeletionFailureException extends ObjectOptimisticLockingFailureException implements HttpThrowable {
    private final HttpStatus httpStatus;

    public EntityDeletionFailureException(@Nonnull HttpStatus httpStatus, @Nullable String msg,
                                          @Nullable Throwable cause) {
        super(msg, cause);
        this.httpStatus = httpStatus;
    }

    public EntityDeletionFailureException( @Nullable String msg) {
        this(HttpStatus.BAD_REQUEST, msg, null);
    }

    public EntityDeletionFailureException(@Nullable Throwable cause) {
        this(HttpStatus.INTERNAL_SERVER_ERROR, null, cause);
    }

    @Nullable
    @Override
    public Integer getCode() {
        return this.httpStatus.value();
    }

    public String getMessage() {
        return StringUtils.firstNonBlank(super.getMessage(), this.httpStatus.getReasonPhrase());
    }
}