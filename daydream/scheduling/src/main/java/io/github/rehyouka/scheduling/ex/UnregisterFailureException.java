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

package io.github.rehyouka.scheduling.ex;

import io.github.rehyouka.pillow.ex.AbstractHttpCheckException;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;

/**
 * @author william
 * @since 2026/12/30
 */
public class UnregisterFailureException extends AbstractHttpCheckException {
    public UnregisterFailureException(@Nonnull Throwable cause) {
        super(cause);
    }
    public UnregisterFailureException(@NotBlank String message) {
        super(message);
    }
}
