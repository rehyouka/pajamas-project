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

import org.springframework.http.HttpStatus;

import java.io.Serial;

import io.github.rehyouka.pillow.ex.AbstractHttpRuntimeException;

/**
 * @author william
 * @since 2026/12/25
 */
public class PajamasEntitySoftDeletionException extends AbstractHttpRuntimeException {
    @Serial
    private static final long serialVersionUID = -4802670329869327260L;

    private PajamasEntitySoftDeletionException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public static PajamasEntitySoftDeletionException idRequired() {
        return new PajamasEntitySoftDeletionException("Id is required.");
    }
}
