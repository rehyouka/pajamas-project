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

package io.github.rehyouka.mvc.validation;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.hibernate.validator.HibernateValidator;
import org.springframework.aop.MethodBeforeAdvice;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.rehyouka.mvc.api.PajamasValidated;
import io.github.rehyouka.mvc.ex.PajamasValidatedArgsException;
import io.github.rehyouka.mvc.ex.PajamasValidatedException;
import io.github.rehyouka.pillow.utils.VmUtil;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * @author william
 * @since 2024/1/14
 */

public class PajamasValidatedAdvice implements MethodBeforeAdvice {
    private static final ValidatorFactory VALIDATOR_FACTORY_FULL;
    private static final ValidatorFactory VALIDATOR_FACTORY_FAIL_FAST;

    private static final Validator VALIDATOR_FULL;
    private static final Validator VALIDATOR_FAIL_FAST;

    static {
        VALIDATOR_FACTORY_FULL = Validation.byProvider(HibernateValidator.class).configure().buildValidatorFactory();
        VALIDATOR_FACTORY_FAIL_FAST =
                Validation.byProvider(HibernateValidator.class).configure().failFast(true).buildValidatorFactory();

        VALIDATOR_FULL = VALIDATOR_FACTORY_FULL.getValidator();
        VALIDATOR_FAIL_FAST = VALIDATOR_FACTORY_FAIL_FAST.getValidator();

        VmUtil.onShutdown(() -> {
            VALIDATOR_FACTORY_FULL.close();
            VALIDATOR_FACTORY_FAIL_FAST.close();
        });
    }

    private static Pair<Integer, PajamasValidated> extractValidatedArg(Method method) {
        Annotation[][] parametersAnnotations = method.getParameterAnnotations();
        Pair<Integer, PajamasValidated> validatedArg = null;
        for (int idx = 0; idx < parametersAnnotations.length; idx++) {
            Annotation[] parameterAnnotations = parametersAnnotations[idx];
            if (ArrayUtils.isEmpty(parameterAnnotations)) {
                continue;
            }
            List<PajamasValidated> annotations = Arrays.stream(parameterAnnotations)
                    .filter(Objects::nonNull)
                    .filter(annotation -> {
                        Class<? extends Annotation> annotationClass = annotation.annotationType();
                        return PajamasValidated.class.equals(annotationClass);
                    })
                    .map(PajamasValidated.class::cast)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(annotations)) {
                continue;
            }
            if (annotations.size() > 1) {
                throw new PajamasValidatedArgsException("extractValidatedArg.annotations.size over 1");
            }
            if (validatedArg != null) {
                throw new PajamasValidatedArgsException("extractValidatedArg.validatedArg over 1");
            }
            validatedArg = Pair.of(idx, annotations.get(0));
        }
        return validatedArg;
    }

    @SuppressWarnings("NullableProblems")
    @Override
    public void before(Method method, Object[] args, Object target) {
        Pair<Integer, PajamasValidated> validatedArgMap = extractValidatedArg(method);
        if (validatedArgMap == null) {
            return;
        }
        Integer argsIdx = validatedArgMap.getKey();
        PajamasValidated annotation = validatedArgMap.getValue();
        Validator validator = annotation.enableFailFast() ? VALIDATOR_FAIL_FAST : VALIDATOR_FULL;
        Class<?>[] groups = annotation.groups();
        Object validatedArg = args[argsIdx];
        Set<ConstraintViolation<Object>> violations = validator.validate(validatedArg, groups);
        if (CollectionUtils.isNotEmpty(violations)) {
            throw new PajamasValidatedException(violations);
        }
    }
}
