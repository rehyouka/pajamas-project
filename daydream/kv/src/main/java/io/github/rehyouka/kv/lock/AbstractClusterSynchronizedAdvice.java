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

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.apache.commons.lang3.StringUtils;

import org.redisson.api.RedissonClient;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;

import io.github.rehyouka.kv.api.ClusterSynchronized;
import io.github.rehyouka.kv.ex.ClusterSynchronizedException;
import io.github.rehyouka.strtmpl.annotation.AbstractStringBindingSupport;
import io.github.rehyouka.strtmpl.annotation.StringBinding;
import io.github.rehyouka.strtmpl.annotation.StringSlot;
import io.github.rehyouka.strtmpl.api.StringTemplateFactory;
import io.github.rehyouka.strtmpl.contexts.ReflectContext;
import io.github.rehyouka.strtmpl.contexts.SlotContext;
import io.github.rehyouka.strtmpl.records.AnnotatedParameterRecord;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2025/9/5
 */
@Slf4j
public class AbstractClusterSynchronizedAdvice extends AbstractStringBindingSupport implements MethodInterceptor {
    private final RedissonClient client;

    protected AbstractClusterSynchronizedAdvice(@Nonnull RedissonClient client,
                                                @Nonnull StringTemplateFactory factory) {
        super(Objects.requireNonNull(factory));
        this.client = Objects.requireNonNull(client);
    }

    @Nullable
    @Override
    public Object invoke(@Nonnull MethodInvocation invocation) throws Throwable {
        Method method = invocation.getMethod();
        Object[] args = invocation.getArguments();
        ClusterSynchronized annotation = invocation.getMethod().getDeclaredAnnotation(ClusterSynchronized.class);
        if (annotation == null) {
            throw new ClusterSynchronizedException("@ClusterSynchronized is required.");
        }
        if (StringUtils.isBlank(annotation.namespace())) {
            throw new ClusterSynchronizedException("@ClusterSynchronized.namespace is required.");
        }
        if (StringUtils.isBlank(annotation.resource())) {
            throw new ClusterSynchronizedException("@ClusterSynchronized.resource is required.");
        }

        String namespace = this.interpret(annotation.namespace(), method, args);
        if (StringUtils.isBlank(namespace)) {
            throw new ClusterSynchronizedException("@ClusterSynchronized.namespace interpreted is blank.");
        }
        String resource = this.interpret(annotation.resource(), method, args);
        if (StringUtils.isBlank(resource)) {
            throw new ClusterSynchronizedException("@ClusterSynchronized.resource interpreted is blank.");
        }

        String lockName = namespace + ":" + resource;
        RLockProxy lock = new RLockProxy(this.client, annotation, lockName);
        log.debug("AbstractClusterSynchronizedAdvice.invoke.lock.created, lockName:[{}]", lockName);
        try {
            boolean acquiredSuccessfully = lock.tryLock();
            log.debug("AbstractClusterSynchronizedAdvice.invoke.lock, lockName:[{}], acquiredSuccessfully:[{}]",
                    lockName, acquiredSuccessfully);
            if (!acquiredSuccessfully) {
                this.onAttemptFails(lockName, method, args);
            } else {
                return invocation.proceed();
            }
        } catch (Exception ex) {
            log.error("AbstractClusterSynchronizedAdvice.invoke.ex.msg:[{}], lockName:[{}]", ex.getMessage(), lockName);
            ReflectionUtils.rethrowException(ex);
        } finally {
            lock.unlock();
            log.debug("AbstractClusterSynchronizedAdvice.invoke.lock.unlock, lockName:[{}]", lockName);
        }
        return null;
    }

    @Nullable
    protected String interpret(@Nonnull String raw, @Nonnull Method method, @Nonnull Object[] args) {
        StringBinding binding = new StringBinding();
        List<AnnotatedParameterRecord<StringSlot>> records = this.lookupSlots(method, args);
        binding.setRaw(raw);
        binding.addContext(new SlotContext(records));
        binding.addContext(new ReflectContext().loadClassName(method.getDeclaringClass()).loadMethodName(method));
        return this.interpretByBinding(binding);
    }

    protected void onAttemptFails(@Nonnull String lockName, @Nonnull Method method, @Nonnull Object[] args) {
        log.warn("AbstractClusterSynchronizedAdvice.onAttemptFails, lockName:[{}]", lockName);
    }
}
