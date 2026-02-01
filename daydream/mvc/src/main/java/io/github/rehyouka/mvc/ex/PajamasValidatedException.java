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

package io.github.rehyouka.mvc.ex;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.Serial;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.rehyouka.pillow.ex.AbstractHttpRuntimeException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.ConstraintViolation;

/**
 * @author william
 * @since 2024/1/14
 * <p>
 * avoid to wrap {@code UndeclaredThrowableException}, define as runtime exception
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class PajamasValidatedException extends AbstractHttpRuntimeException {
    @Serial
    private static final long serialVersionUID = -9162851423998893716L;

    public PajamasValidatedException(@Nonnull Set<ConstraintViolation<Object>> violations) {
        super(HttpStatus.BAD_REQUEST, violations2Message(violations));
    }

    @Nullable
    private static String violations2Message(@Nullable Set<ConstraintViolation<Object>> violations) {
        if (CollectionUtils.isNotEmpty(violations)) {
            return violations
                    .stream()
                    .filter(Objects::nonNull)
                    .map(ConstraintViolation::getMessage)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.joining(";"));
        }
        return null;
    }
}
