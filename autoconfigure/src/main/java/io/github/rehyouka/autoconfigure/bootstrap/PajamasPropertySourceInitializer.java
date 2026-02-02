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

package io.github.rehyouka.autoconfigure.bootstrap;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.util.ClassUtils;

import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 10/10/2024
 */
@Slf4j
@RequiredArgsConstructor
public class PajamasPropertySourceInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
    private static final String PROP_SRC_NAME = "PROPERTY_SOURCE_PAJAMAS_STARTER";

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        ConfigurableEnvironment environment = applicationContext.getEnvironment();
        Class<?> bootClass = PajamasAppRunListener.APPLICATION.getMainApplicationClass();
        PropertySource<?> propertySource = environment.getPropertySources().get(PROP_SRC_NAME);
        if (propertySource == null) {
            String basePackage = ClassUtils.getPackageName(bootClass);
            Map<String, Object> presetMap = new HashMap<>();
            presetMap.put(PajamasPropertyNames.BOOT_CLASS_NAME, bootClass.getName());
            presetMap.put(PajamasPropertyNames.BASE_PACKAGE_APP, basePackage);
            propertySource = new MapPropertySource(PROP_SRC_NAME, presetMap);
            environment.getPropertySources().addLast(propertySource);
            log.debug("propertySource[{}] is null, but created", PROP_SRC_NAME);
        }
    }
}
