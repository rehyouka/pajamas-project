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

package io.github.rehyouka.mvc.err;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.github.rehyouka.mvc.ex.HttpThrowableHandlingException;
import io.github.rehyouka.pillow.api.HttpThrowable;
import io.github.rehyouka.pillow.utils.FunctionUtil;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2025/2/20
 */
@Slf4j
public abstract class AbstractHttpThrowableHandlerSupport implements Ordered {
    private static final HttpStatus HTTP_STATUS_DEFAULT = HttpStatus.INTERNAL_SERVER_ERROR;
    protected static final MediaType CONTENT_TYPE = MediaType.TEXT_PLAIN;
    private final String defaultMessage;

    protected AbstractHttpThrowableHandlerSupport(@Nullable String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    /**
     * @param request  request
     * @param response response
     * @param ex       ex
     * @return handled handled
     * @author william
     * @since 2026/2/25
     */
    protected boolean handle(HttpServletRequest request, HttpServletResponse response, Exception ex) {
        try {
            if (ex == null) {
                throw new IllegalArgumentException("ex is required");
            }
            if (response.isCommitted()) {
                log.warn("response had been committed", ex);
                return false;
            }
            Definition definition = tryParseDefinition(ex);
            if (definition == null) {
                return false;
            }
            response.setStatus(definition.code());
            response.setContentType(CONTENT_TYPE.toString());
            if (StringUtils.isNotBlank(definition.message())) {
                try (var writer = response.getWriter()) {
                    writer.write(definition.message());
                    writer.flush();
                }
            }
        } catch (Exception anyEx) {
            log.error("HttpThrowable handling exception", anyEx);
            throw new HttpThrowableHandlingException(anyEx);
        }
        return true;
    }

    @Nullable
    private Definition tryParseDefinition(@Nonnull Throwable ex) {
        Definition definition = null;
        if (ex instanceof HttpThrowable httpThrowable) {
            HttpStatus httpStatus = this.tryExtractAnnotation(httpThrowable);
            int code = ObjectUtils.firstNonNull(
                    httpThrowable.getCode(),
                    FunctionUtil.applyIfNonnull(httpStatus, HttpStatus::value),
                    HTTP_STATUS_DEFAULT.value()
            );
            String message = StringUtils.firstNonBlank(
                    httpThrowable.getMessage(),
                    FunctionUtil.applyIfNonnull(httpStatus, HttpStatus::getReasonPhrase),
                    this.defaultMessage,
                    HTTP_STATUS_DEFAULT.getReasonPhrase()
            );
            definition = new Definition(code, message);
        }
        return definition;
    }

    @Nullable
    private HttpStatus tryExtractAnnotation(@Nonnull HttpThrowable httpThrowable) {
        ResponseStatus annotation = AnnotatedElementUtils.getMergedAnnotation(httpThrowable.getClass(),
                ResponseStatus.class);
        return FunctionUtil.applyIfNonnull(annotation, ResponseStatus::value);
    }

    private record Definition(int code, String message) {
    }
}
