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

package io.github.rehyouka.captcha.utils;

import com.google.code.kaptcha.Constants;
import com.google.code.kaptcha.util.Config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.Properties;

import io.github.rehyouka.captcha.constants.CaptchaPropertyKeysConstants;
import io.github.rehyouka.captcha.textProducer.SimpleArithmeticTextProducer;
import lombok.Setter;

@Setter
public class KaptchaProperties {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private String borderEnabled;
    private String borderColor;
    private String borderThickness;
    private String noiseColor;
    private String noiseImplClass;
    private String producerImplClass;
    private String textProducerImplClass;
    private String textProducerCharString;
    private String textProducerCharLength;
    private String textProducerCharSpace;
    private String textProducerFontNames;
    private String textProducerFontColor;
    private String textProducerFontSize;
    private String backgroundImplClass;
    private String backgroundClearFrom;
    private String backgroundClearTo;
    private String imageWidth;
    private String imageHeight;
    private String wordRenderImplClass;
    private String obscurificatorImplClass;

    /**
     * @see SimpleArithmeticTextProducer
     */
    private String simpleArithmeticTextProducerBaseValue;
    private String simpleArithmeticTextProducerStep;
    private String simpleArithmeticTextProducerTimes;

    @JsonProperty(Constants.KAPTCHA_BORDER)
    public String getBorderEnabled() {
        return borderEnabled;
    }

    @JsonProperty(Constants.KAPTCHA_BORDER_COLOR)
    public String getBorderColor() {
        return borderColor;
    }

    @JsonProperty(Constants.KAPTCHA_BORDER_THICKNESS)
    public String getBorderThickness() {
        return borderThickness;
    }

    @JsonProperty(Constants.KAPTCHA_NOISE_COLOR)
    public String getNoiseColor() {
        return noiseColor;
    }

    @JsonProperty(Constants.KAPTCHA_NOISE_IMPL)
    public String getNoiseImplClass() {
        return noiseImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_OBSCURIFICATOR_IMPL)
    public String getObscurificatorImplClass() {
        return obscurificatorImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_PRODUCER_IMPL)
    public String getProducerImplClass() {
        return producerImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_IMPL)
    public String getTextProducerImplClass() {
        return textProducerImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_STRING)
    public String getTextProducerCharString() {
        return textProducerCharString;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH)
    public String getTextProducerCharLength() {
        return textProducerCharLength;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_CHAR_SPACE)
    public String getTextProducerCharSpace() {
        return textProducerCharSpace;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES)
    public String getTextProducerFontNames() {
        return textProducerFontNames;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR)
    public String getTextProducerFontColor() {
        return textProducerFontColor;
    }

    @JsonProperty(Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE)
    public String getTextProducerFontSize() {
        return textProducerFontSize;
    }

    @JsonProperty(Constants.KAPTCHA_WORDRENDERER_IMPL)
    public String getWordRenderImplClass() {
        return wordRenderImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_BACKGROUND_IMPL)
    public String getBackgroundImplClass() {
        return backgroundImplClass;
    }

    @JsonProperty(Constants.KAPTCHA_BACKGROUND_CLR_FROM)
    public String getBackgroundClearFrom() {
        return backgroundClearFrom;
    }

    @JsonProperty(Constants.KAPTCHA_BACKGROUND_CLR_TO)
    public String getBackgroundClearTo() {
        return backgroundClearTo;
    }

    @JsonProperty(Constants.KAPTCHA_IMAGE_WIDTH)
    public String getImageWidth() {
        return imageWidth;
    }

    @JsonProperty(Constants.KAPTCHA_IMAGE_HEIGHT)
    public String getImageHeight() {
        return imageHeight;
    }

    @JsonProperty(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_BASE_VALUE)
    public String getSimpleArithmeticTextProducerBaseValue() {
        return simpleArithmeticTextProducerBaseValue;
    }

    @JsonProperty(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_STEP)
    public String getSimpleArithmeticTextProducerStep() {
        return simpleArithmeticTextProducerStep;
    }

    @JsonProperty(CaptchaPropertyKeysConstants.TEXT_PRODUCER_SIMPLE_ARITHMETIC_TIMES)
    public String getSimpleArithmeticTextProducerTimes() {
        return simpleArithmeticTextProducerTimes;
    }

    @SuppressWarnings("unchecked")
    public Config toConfig() {
        Map<String, String> propertyMap = MAPPER.convertValue(this, Map.class);
        Properties properties = new Properties();
        if (MapUtils.isNotEmpty(propertyMap)) {
            for (Map.Entry<String, String> entry : propertyMap.entrySet()) {
                if (StringUtils.isNoneBlank(entry.getKey(), entry.getValue())) {
                    properties.setProperty(entry.getKey(), entry.getValue());
                }
            }
        }
        return new Config(properties);
    }
}