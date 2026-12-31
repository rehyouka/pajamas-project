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

package io.github.rehyouka.ctx.property;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

import java.util.Map;

import io.github.rehyouka.ctx.api.ConditionalOnAllProperties;
import io.github.rehyouka.ctx.ex.AllPropertiesConditionException;

public class AllPropertiesCondition implements Condition {

    @SuppressWarnings("unchecked")
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        Map<String, Object> attributes = metadata.getAnnotationAttributes(ConditionalOnAllProperties.class.getName());
        if (MapUtils.isEmpty(attributes)) {
            return false;
        }

        AnnotationAttributes[] propertyAttributes =
                (AnnotationAttributes[]) attributes.get("value");
        if (propertyAttributes != null) {
            Environment environment = context.getEnvironment();

            for (AnnotationAttributes attribute : propertyAttributes) {
                String name = attribute.getString("name");
                String expectedValue = attribute.getString("havingValue");
                boolean matchIfMissing = attribute.getBoolean("matchIfMissing");

                if (StringUtils.isBlank(name)) {
                    throw new AllPropertiesConditionException("@ConditionalOnAllProperties.Condition.name is blank.");
                }
                if (StringUtils.isBlank(expectedValue)) {
                    throw new AllPropertiesConditionException("@ConditionalOnAllProperties.Condition.expectedValue is" +
                            " " +
                            "blank, name is " + name);
                }

                String actualValue = environment.getProperty(name);
                if (StringUtils.isBlank(actualValue)) {
                    if (!matchIfMissing) {
                        return false;
                    }
                } else {
                    if (!StringUtils.equals(expectedValue, actualValue)) {
                        return false;
                    }
                }
            }
        }

        return true;
    }
}