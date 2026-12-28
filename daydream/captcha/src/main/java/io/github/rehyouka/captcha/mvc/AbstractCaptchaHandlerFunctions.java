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

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.Optional;

import io.github.rehyouka.captcha.api.CaptchaEndpointSupport;
import io.github.rehyouka.captcha.ex.CaptchaArgumentException;
import io.github.rehyouka.captcha.ex.CaptchaSessionException;
import io.github.rehyouka.captcha.ex.CaptchaValidationException;
import io.github.rehyouka.captcha.experimental.CaptchaFingerprint;
import io.github.rehyouka.captcha.utils.ServletUtil;
import jakarta.annotation.Nonnull;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2025/2/22
 */
@Slf4j
public abstract class AbstractCaptchaHandlerFunctions extends CaptchaEndpointSupport {
    protected AbstractCaptchaHandlerFunctions(Producer producer, String headerName, boolean retryable) {
        super(producer, headerName, retryable);
    }

    public void handleGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CaptchaFingerprint fingerprint = null;
        try {
            fingerprint = this.createFingerprint();
            log.debug("fingerprint:{}", fingerprint);
            this.storeFingerprint(req, fingerprint);

            // return a jpeg
            resp.setContentType(CONTENT_TYPE_JPEG.toString());
            // Set to expire far in the past.
            resp.setDateHeader("Expires", 0);
            // Set standard HTTP/1.1 no-cache headers.
            resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            // Set IE extended HTTP/1.1 no-cache headers (use addHeader).
            resp.addHeader("Cache-Control", "post-check=0, pre-check=0");
            // Set standard HTTP/1.0 no-cache header.
            resp.setHeader("Pragma", "no-cache");
            resp.setHeader(this.headerName, fingerprint.getId());

            this.puzzle2OutputStream(fingerprint.getPuzzle(), resp.getOutputStream());
            this.handleGetOnSuccess(fingerprint);
        } catch (IOException ex) {
            this.handleGetOnFailure(fingerprint, ex);
            throw ex;
        }
    }

    public void handlePost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fingerprintId = req.getHeader(this.headerName);
        if (StringUtils.isBlank(fingerprintId)) {
            throw new CaptchaArgumentException("captcha id is required as a header.");
        }
        String input = ServletUtil.readPlainText(req);
        if (StringUtils.isBlank(input)) {
            throw new CaptchaArgumentException("input is required.");
        }

        Optional<CaptchaFingerprint> optionalFingerprint = this.lookupFingerprint(req, fingerprintId);
        log.trace("fingerprintId: [{}], input :[{}], optionalFingerprint.isPresent:[{}]", fingerprintId, input,
                optionalFingerprint.isPresent());
        if (optionalFingerprint.isEmpty()) {
            throw new CaptchaSessionException("captcha fingerprint cannot be found.");
        }

        boolean done = false;
        try {
            if (!StringUtils.equals(optionalFingerprint.get().getSolution(), input)) {
                this.handlePostOnInvalidated(optionalFingerprint.get());
                throw new CaptchaValidationException("The captcha entered is incorrect");
            }

            this.handlePostOnValidated(optionalFingerprint.get());
            done = true;
        } finally {
            if (done || !this.retryable) {
                this.cleanFingerprint(req, optionalFingerprint.get());
            }
        }
    }

    protected abstract void storeFingerprint(@Nonnull HttpServletRequest req, @Nonnull CaptchaFingerprint fingerprint);

    @Nonnull
    protected abstract Optional<CaptchaFingerprint> lookupFingerprint(@Nonnull HttpServletRequest req,
                                                                      @Nonnull String id);

    protected abstract void cleanFingerprint(@Nonnull HttpServletRequest req, @Nonnull CaptchaFingerprint fingerprint);
}
