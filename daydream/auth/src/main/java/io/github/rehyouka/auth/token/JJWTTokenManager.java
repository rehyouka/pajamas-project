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


import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import io.github.rehyouka.auth.utils.RandomUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.jackson.io.JacksonSerializer;

/**
 * @author william
 * @since 2024/6/23
 */
public class JJWTTokenManager extends AbstractTokenManager {
    private static final SignatureAlgorithm ALGORITHM_SIGNATURE;
    private static final String ALGORITHM_CRYPTO;

    static {
        ALGORITHM_SIGNATURE = SignatureAlgorithm.HS256;
        ALGORITHM_CRYPTO = SignatureAlgorithm.HS256.getJcaName();
    }

    private final String issuer;
    private final SecretKey signatureSecretKey;

    public JJWTTokenManager(long ttl, String issuer, String secretKey) {
        super(ttl);
        this.issuer = issuer;
        byte[] encodedKey = Base64.getDecoder().decode(secretKey);
        this.signatureSecretKey = new SecretKeySpec(encodedKey, 0, encodedKey.length, ALGORITHM_CRYPTO);
    }

    @Override
    public String doEncrypt(String userId, long ttl) {
        Date issuedAt = new Date();
        Date expiredAt = new Date(issuedAt.getTime() + ttl);
        return Jwts
                .builder()
                .setId(RandomUtil.uuid())
                .setSubject(userId)
                .setIssuer(this.issuer)
                .setIssuedAt(issuedAt)
                .signWith(this.signatureSecretKey, ALGORITHM_SIGNATURE)
                .setExpiration(expiredAt)
                .serializeToJsonWith(new JacksonSerializer<>())
                .compact();
    }

    @Override
    public String doDecrypt(String token) {
        return Jwts
                .parserBuilder()
                .requireIssuer(this.issuer)
                .setSigningKey(this.signatureSecretKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }
}
