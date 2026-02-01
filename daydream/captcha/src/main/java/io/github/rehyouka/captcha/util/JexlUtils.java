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

package io.github.rehyouka.captcha.util;

import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlContext;
import org.apache.commons.jexl3.MapContext;
import org.apache.commons.lang3.ObjectUtils;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/9/22
 */
public final class JexlUtils {
    private static final JexlContext CONTEXT_EMPTY = new MapContext();

    private JexlUtils() {
    }

    @Nullable
    public static <T> T literalsCalculate(@Nonnull String expression, @Nonnull Class<T> typeClass) {
        T result = null;
        if (ObjectUtils.allNotNull(expression, typeClass)) {
            Object evaluationResult = new JexlBuilder()
                    .create()
                    .createExpression(expression)
                    .evaluate(CONTEXT_EMPTY);
            result = typeClass.cast(evaluationResult);
        }
        return result;
    }
}
