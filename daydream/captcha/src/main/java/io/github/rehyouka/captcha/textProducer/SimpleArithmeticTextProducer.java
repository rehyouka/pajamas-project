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

package io.github.rehyouka.captcha.textProducer;

import com.google.code.kaptcha.util.Config;
import com.google.code.kaptcha.util.Configurable;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Properties;
import java.util.Random;

import io.github.rehyouka.captcha.api.PuzzlingTextProducer;
import io.github.rehyouka.captcha.constants.CaptchaPropertyEntries;
import io.github.rehyouka.captcha.ex.CaptchaArithmeticException;
import io.github.rehyouka.captcha.ex.CaptchaPropertyException;
import io.github.rehyouka.captcha.util.JexlUtils;
import jakarta.annotation.Nonnull;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 8/7/2024
 */
@Slf4j
public class SimpleArithmeticTextProducer extends Configurable implements PuzzlingTextProducer {
    private static final Random RANDOM;
    private static final Properties PROPERTIES_DEFAULT;

    static {
        RANDOM = new Random();
        PROPERTIES_DEFAULT = new Properties();
        for (CaptchaPropertyEntries property : CaptchaPropertyEntries.values()) {
            PROPERTIES_DEFAULT.put(property.getKey(), property.getDefaultValue());
        }
    }

    private int baseValue;
    private int step;
    private int bound;

    private static int getPropertyValue(String key, Properties properties) {
        if (MapUtils.isEmpty(properties)) {
            return Integer.parseInt(PROPERTIES_DEFAULT.getProperty(key));
        }
        String value = properties.getProperty(key, PROPERTIES_DEFAULT.getProperty(key));
        log.trace("getPropertyValue.key: [{}], value: [{}]", key, value);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new CaptchaPropertyException("valid property formatting ,key: " + key, ex);
        }
    }

    private static String plusIfNecessary(boolean ifNecessary) {
        return ifNecessary ? "+" : "";
    }

    private int randomOne() {
        int times = RANDOM.nextInt(this.bound);
        return this.baseValue + (times * this.step);
    }

    @Nonnull
    @Override
    public String puzzle() {
        int num1 = this.randomOne();
        int num2 = this.randomOne();
        String text = StringUtils.join(num1, plusIfNecessary(num2 >= 0), num2);
        log.trace("puzzle.num1: [{}], num2: [{}], text: [{}]", num1, num2, text);
        return text;
    }

    @Nonnull
    @Override
    public String solve(@Nonnull String puzzle) {
        Integer answer = JexlUtils.literalsCalculate(puzzle, Integer.class);
        log.trace("puzzle: [{}], answer: [{}]", puzzle, answer);
        if (answer == null) {
            throw new CaptchaArithmeticException("answer is blank");
        }
        return answer.toString();
    }

    @Override
    public String getText() {
        throw new UnsupportedOperationException("SimpleArithmeticTextProducer is a Puzzling class.");
    }

    @Override
    public void setConfig(Config config) {
        log.debug("setConfig.config.properties: [{}]", config.getProperties());
        super.setConfig(config);
        this.afterPropertiesSet(config.getProperties());
    }

    private void afterPropertiesSet(Properties properties) {
        this.baseValue =
                getPropertyValue(CaptchaPropertyEntries.TEXT_PRODUCER_SIMPLE_ARITHMETIC_BASE_VALUE.getKey(),
                        properties);
        this.step = getPropertyValue(CaptchaPropertyEntries.TEXT_PRODUCER_SIMPLE_ARITHMETIC_STEP.getKey(),
                properties);
        this.bound = getPropertyValue(CaptchaPropertyEntries.TEXT_PRODUCER_SIMPLE_ARITHMETIC_TIMES.getKey(),
                properties) + 1;
        log.trace("afterPropertiesSet.baseValue: [{}], step: [{}], bound: [{}]", this.baseValue, this.step, this.bound);
        if (this.bound <= 0) {
            throw new CaptchaPropertyException("The times property value must be Gt or Eq 0");
        }
    }
}
