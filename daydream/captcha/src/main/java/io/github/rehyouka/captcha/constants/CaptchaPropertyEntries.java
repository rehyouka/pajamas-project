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

package io.github.rehyouka.captcha.constants;

import lombok.Getter;

/**
 * @author william
 * @since 8/9/2024
 */
@Getter
public enum CaptchaPropertyEntries {
    TEXT_PRODUCER_SIMPLE_ARITHMETIC_BASE_VALUE(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_BASE_VALUE, "-100"),
    TEXT_PRODUCER_SIMPLE_ARITHMETIC_STEP(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_STEP, "1"),
    TEXT_PRODUCER_SIMPLE_ARITHMETIC_TIMES(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_TIMES, "200");

    private final String key;
    private final String defaultValue;

    CaptchaPropertyEntries(final String key, final String defaultValue) {
        this.key = key;
        this.defaultValue = defaultValue;
    }
}
