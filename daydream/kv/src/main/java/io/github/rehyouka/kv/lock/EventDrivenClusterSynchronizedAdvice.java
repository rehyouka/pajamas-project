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

package io.github.rehyouka.kv.lock;

import org.redisson.api.RedissonClient;
import org.springframework.context.ApplicationEventPublisher;

import java.lang.reflect.Method;
import java.util.Objects;

import io.github.rehyouka.kv.events.ClusterSynchronizedAttemptFailureEvent;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2024/4/15
 */
public class EventDrivenClusterSynchronizedAdvice extends AbstractClusterSynchronizedAdvice {
    private final ApplicationEventPublisher eventPublisher;

    public EventDrivenClusterSynchronizedAdvice(@Nonnull ApplicationEventPublisher eventPublisher,
                                                @Nonnull RedissonClient client,
                                                @Nonnull StringTemplateFactory factory) {
        super(client, factory);
        this.eventPublisher = Objects.requireNonNull(eventPublisher);
    }

    @Override
    protected void onAttemptFails(@Nonnull String lockName, @Nonnull Method method, @Nonnull Object[] args) {
        super.onAttemptFails(lockName, method, args);
        this.eventPublisher.publishEvent(new ClusterSynchronizedAttemptFailureEvent(lockName, method, args));
    }
}
