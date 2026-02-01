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

import org.redisson.api.map.MapWriter;
import org.redisson.api.map.WriteMode;
import org.redisson.api.options.LocalCachedMapOptions;
import org.redisson.api.options.LocalCachedMapParams;

import java.time.Duration;

import lombok.Data;

/**
 * @author william
 * @see LocalCachedMapParams
 * @since 2025/4/24
 */
@Data
public class Caching {
    private String namespace;
    /**
     * by default, 0 (timeout is not applied)
     */
    private Duration maxIdle = Duration.ofMillis(0);
    /**
     * by default, 0 (timeout is not applied)
     */
    private Duration ttl = Duration.ofMillis(0);
    ;
    /**
     * Defines local cache size.
     */
    private Integer size = 0;
    /**
     * Defines Cache provider used as local cache store.
     */
    private LocalCachedMapOptions.CacheProvider provider = LocalCachedMapOptions.CacheProvider.REDISSON;
    /**
     * Defines local cache eviction policy.
     */
    private LocalCachedMapOptions.EvictionPolicy evictionPolicy = LocalCachedMapOptions.EvictionPolicy.NONE;
    /**
     * Defines local cache synchronization strategy.
     */
    private LocalCachedMapOptions.SyncStrategy syncStrategy = LocalCachedMapOptions.SyncStrategy.INVALIDATE;
    /**
     * Various strategies to avoid stale objects in local cache.
     * Handle cases when map instance has been disconnected for a while.
     */
    private LocalCachedMapOptions.ReconnectionStrategy reconnectionStrategy =
            LocalCachedMapOptions.ReconnectionStrategy.NONE;
    /**
     * Defines store mode of cache data.
     */
    private LocalCachedMapOptions.StoreMode storeMode = LocalCachedMapOptions.StoreMode.LOCALCACHE_REDIS;
    /**
     * Defines whether to store a cache miss into the local cache.
     */
    private Boolean storeCacheMiss = false;
    private WriteMode writeMode = WriteMode.WRITE_THROUGH;
    /**
     * Sets write behind tasks batch size.
     * All updates accumulated into a batch of specified size and written with {@link MapWriter}.
     */
    private Integer writeBehindBatchSize = 50;
    /**
     * Delay in milliseconds.
     * Sets write behind tasks execution delay.
     * All updates written with {@link MapWriter} and lag not more than specified delay.
     */
    private Integer writeBehindDelay = 1000;
    /**
     * Currently, only UTF_8 character sets are supported.
     */
    private CachingCodecs codec = CachingCodecs.STRING;
}