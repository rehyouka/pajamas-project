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

package io.github.rehyouka.captcha.mvc;

import com.google.code.kaptcha.Producer;

import java.util.Optional;

import io.github.rehyouka.captcha.experimental.CaptchaFingerprint;
import jakarta.annotation.Nonnull;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @author william
 * @since 2025/2/23
 */
public class SessionCaptchaHandlerFunctions extends AbstractCaptchaHandlerFunctions {
    private final String sessionName;

    public SessionCaptchaHandlerFunctions(Producer producer, String headerName, boolean retryable, String sessionName) {
        super(producer, headerName, retryable);
        this.sessionName = sessionName;
    }

    @Override
    protected void storeFingerprint(@Nonnull HttpServletRequest req, @Nonnull CaptchaFingerprint fingerprint) {
        req.getSession().setAttribute(this.sessionName, fingerprint);
    }

    @Nonnull
    @Override
    protected Optional<CaptchaFingerprint> lookupFingerprint(@Nonnull HttpServletRequest req, @Nonnull String id) {
        return Optional.ofNullable((CaptchaFingerprint) req.getSession().getAttribute(this.sessionName));
    }

    @Override
    protected void cleanFingerprint(@Nonnull HttpServletRequest req, @Nonnull CaptchaFingerprint fingerprint) {
        req.getSession().removeAttribute(this.sessionName);
    }
}
