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

package io.github.rehyouka.captcha.api;

import com.google.code.kaptcha.Producer;

import org.springframework.http.MediaType;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;
import java.util.UUID;

import javax.imageio.ImageIO;

import io.github.rehyouka.captcha.ex.CaptchaIoException;
import io.github.rehyouka.captcha.experimental.CaptchaFingerprint;
import jakarta.annotation.Nonnull;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2025/2/22
 */
@Slf4j
@RequiredArgsConstructor
public abstract class CaptchaEndpointSupport {
    protected static final MediaType CONTENT_TYPE_JPEG = MediaType.IMAGE_JPEG;
    private static final String SUFFIX_IMAGE = "jpg";
    protected final Producer producer;
    protected final String headerName;
    protected final boolean retryable;

    @PostConstruct
    private void postConstruct() {
        ImageIO.setUseCache(false);
    }

    @Nonnull
    protected CaptchaFingerprint createFingerprint() {
        String id = UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis();
        if (this.producer instanceof Puzzling) {
            String puzzle = ((Puzzling) this.producer).puzzle();
            String solution = ((Puzzling) this.producer).solve(puzzle);
            return new CaptchaFingerprint(id, timestamp, puzzle, solution);
        } else {
            String text = this.producer.createText();
            return new CaptchaFingerprint(id, timestamp, text);
        }
    }

    protected void puzzle2OutputStream(@Nonnull String puzzle, @Nonnull OutputStream os) throws IOException {
        try (os) {
            BufferedImage image = this.producer.createImage(Objects.requireNonNull(puzzle));
            ImageIO.write(image, SUFFIX_IMAGE, Objects.requireNonNull(os));
        }
    }

    @Nonnull
    protected byte[] puzzle2ByteArr(@Nonnull String puzzle) {
        try {
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            this.puzzle2OutputStream(puzzle, os);
            return os.toByteArray();
        } catch (IOException ex) {
            throw new CaptchaIoException("I/O Error thrown as creating image.", ex);
        }
    }

    protected void handleGetOnSuccess(CaptchaFingerprint fingerprint) {
        log.debug("handleGetOnSuccess fingerprint:{}", fingerprint);
    }

    protected void handleGetOnFailure(CaptchaFingerprint fingerprint, Throwable throwable) {
        log.debug("handleGetOnFailure fingerprint:{} throwable.message:{}", fingerprint, throwable.getMessage());
    }

    protected void handlePostOnValidated(CaptchaFingerprint fingerprint) {
        log.debug("handlePostOnValidated fingerprint:{}", fingerprint);
    }

    protected void handlePostOnInvalidated(CaptchaFingerprint fingerprint) {
        log.debug("handlePostOnInvalidated fingerprint:{}", fingerprint);
    }
}
