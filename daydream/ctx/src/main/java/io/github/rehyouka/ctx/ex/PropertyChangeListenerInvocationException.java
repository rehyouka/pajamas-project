/*
 * Copyright 2027 the original author or authors.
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

package io.github.rehyouka.ctx.ex;

import io.github.rehyouka.pillow.ex.AbstractHttpCheckException;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2027/1/1
 */
public class PropertyChangeListenerInvocationException extends AbstractHttpCheckException {
    public PropertyChangeListenerInvocationException(@Nonnull String message) {
        super(message);
    }

    public PropertyChangeListenerInvocationException(@Nonnull Throwable cause) {
        super(cause);
    }
}
