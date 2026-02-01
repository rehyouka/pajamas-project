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

import org.redisson.client.codec.Codec;
import org.redisson.client.codec.StringCodec;
import org.redisson.codec.JsonJacksonCodec;

import java.util.HashMap;
import java.util.Map;

/**
 * @author william
 * @since 2025/1/17
 */
public enum CachingCodecs {
    STRING, JSON;

    private static final Map<String, Codec> mappings;

    static {
        mappings = new HashMap<>(16);
        mappings.put(STRING.name(), new StringCodec());
        mappings.put(JSON.name(), new JsonJacksonCodec());
    }

    public Codec toImpl() {
        return mappings.get(this.name());
    }
}