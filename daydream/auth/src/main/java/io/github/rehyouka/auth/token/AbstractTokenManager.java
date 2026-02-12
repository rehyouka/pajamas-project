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

package io.github.rehyouka.auth.token;

import org.apache.commons.lang3.StringUtils;

import io.github.rehyouka.auth.ex.TokenException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2024/6/23
 */
@Getter
@RequiredArgsConstructor
public abstract class AbstractTokenManager {
    private final Long ttl;

    public String encrypt(String identifier) {
        if (StringUtils.isBlank(identifier)) {
            throw new TokenException("encrypt.identifier is blank.");
        }
        try {
            return this.doEncrypt(identifier, this.ttl);
        } catch (Exception ex) {
            throw new TokenException("failed to encrypt.", ex);
        }
    }

    protected abstract String doEncrypt(String identifier, long ttl);

    public String decrypt(String token) {
        if (StringUtils.isBlank(token)) {
            throw new TokenException("decrypt.token is blank.");
        }
        try {
            return this.doDecrypt(token);
        } catch (Exception ex) {
            throw new TokenException("failed to decrypt.", ex);
        }
    }

    public abstract String doDecrypt(String token);
}
