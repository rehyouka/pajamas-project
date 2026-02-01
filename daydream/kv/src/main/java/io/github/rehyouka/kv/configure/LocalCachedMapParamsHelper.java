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

package io.github.rehyouka.kv.configure;

import org.redisson.api.options.LocalCachedMapOptions;

import java.util.Objects;

import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2025/1/18
 */
public final class LocalCachedMapParamsHelper {
    private LocalCachedMapParamsHelper() {
    }

    @Nonnull
    public static <K, V> LocalCachedMapOptions<K, V> fromCaching(@Nonnull Caching caching) {
        return LocalCachedMapOptions
                .<K, V>name(Objects.requireNonNull(caching).getNamespace())
                .maxIdle(caching.getMaxIdle())
                .timeToLive(caching.getTtl())
                .cacheSize(caching.getSize())
                .cacheProvider(caching.getProvider())
                .evictionPolicy(caching.getEvictionPolicy())
                .syncStrategy(caching.getSyncStrategy())
                .reconnectionStrategy(caching.getReconnectionStrategy())
                .storeMode(caching.getStoreMode())
                .storeCacheMiss(caching.getStoreCacheMiss())
                .writeMode(caching.getWriteMode())
                .writeBehindBatchSize(caching.getWriteBehindBatchSize())
                .writeBehindDelay(caching.getWriteBehindDelay());
    }
}