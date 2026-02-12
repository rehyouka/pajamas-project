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

package io.github.rehyouka.auth.authenticate;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.LdapShaPasswordEncoder;
import org.springframework.security.crypto.password.Md4PasswordEncoder;
import org.springframework.security.crypto.password.MessageDigestPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.crypto.password.StandardPasswordEncoder;
import org.springframework.security.crypto.scrypt.SCryptPasswordEncoder;

import lombok.Getter;

/**
 * @author william
 * @see PasswordEncoderFactories#createDelegatingPasswordEncoder()
 * @since 2024/11/3
 */
@Getter
public enum PasswordEncoderEntry {
    BCRYPT("bcrypt", new BCryptPasswordEncoder()),
    @SuppressWarnings("deprecation") LDAP("ldap", new LdapShaPasswordEncoder()),
    @SuppressWarnings("deprecation") MD4("MD4", new Md4PasswordEncoder()),
    @SuppressWarnings("deprecation") MD5("MD5", new MessageDigestPasswordEncoder("MD5")),
    @SuppressWarnings("deprecation") NOOP("noop", NoOpPasswordEncoder.getInstance()),
    PBKDF2("pbkdf2", Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()),
    SCRYPT("scrypt", SCryptPasswordEncoder.defaultsForSpringSecurity_v5_8()),
    @SuppressWarnings("deprecation") SHA_1("SHA-1", new MessageDigestPasswordEncoder("SHA-1")),
    @SuppressWarnings("deprecation") SHA_256("SHA-256", new MessageDigestPasswordEncoder("SHA-256")),
    @SuppressWarnings("deprecation") SHA256("sha256", new StandardPasswordEncoder()),
    ARGON2("argon2", Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8());

    private final String id;
    private final PasswordEncoder instance;

    PasswordEncoderEntry(String id, PasswordEncoder instance) {
        this.id = id;
        this.instance = instance;
    }
}
