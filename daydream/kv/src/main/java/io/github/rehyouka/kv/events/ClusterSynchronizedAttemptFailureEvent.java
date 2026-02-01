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

package io.github.rehyouka.kv.events;

import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.lang.reflect.Method;

import jakarta.annotation.Nonnull;
import lombok.Getter;

/**
 * @author william
 * @since 2025/9/5
 */
@Getter
public class ClusterSynchronizedAttemptFailureEvent extends ApplicationEvent {
    @Serial
    private static final long serialVersionUID = -702676135928482305L;
    private final Method method;
    private final Object[] args;
    public ClusterSynchronizedAttemptFailureEvent(@Nonnull String lockName, @Nonnull Method method,
                                                  @Nonnull Object[] args) {
        super(lockName);
        this.method = method;
        this.args = args;
    }
}
