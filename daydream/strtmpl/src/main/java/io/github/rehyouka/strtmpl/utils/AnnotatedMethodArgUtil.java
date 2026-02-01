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

package io.github.rehyouka.strtmpl.utils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

import io.github.rehyouka.strtmpl.records.AnnotatedParameterRecord;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/29
 */
public class AnnotatedMethodArgUtil {
    private AnnotatedMethodArgUtil() {
    }

    @Nonnull
    public static <T extends Annotation> List<AnnotatedParameterRecord<T>> extractAnnotatedParameters(
            @Nonnull Method method, @Nullable Object[] args, @Nonnull Class<T> annotationClass) {
        List<AnnotatedParameterRecord<T>> records = new ArrayList<>();
        if (args != null && args.length > 0) {
            Parameter[] parameters = method.getParameters();
            for (int idx = 0; idx < parameters.length; idx++) {
                Parameter parameter = parameters[idx];
                if (parameter.isAnnotationPresent(annotationClass)) {
                    T annotation = parameter.getAnnotation(annotationClass);
                    Object value = args[idx];
                    records.add(new AnnotatedParameterRecord<T>(idx, parameter, annotation, value));
                }
            }
        }
        return records;
    }
}
