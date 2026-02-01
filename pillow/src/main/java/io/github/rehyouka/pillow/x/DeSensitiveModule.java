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

package io.github.rehyouka.pillow.x;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;

import java.util.List;
import java.util.stream.Collectors;

import io.github.rehyouka.pillow.api.Sensitive;

/**
 * @author william
 * @since 2025/2/9
 */
public class DeSensitiveModule extends SimpleModule {
    @Override
    public void setupModule(SetupContext context) {
        super.setupModule(context);
        context.addBeanSerializerModifier(new BeanSerializerModifier());
    }

    private static class BeanSerializerModifier extends com.fasterxml.jackson.databind.ser.BeanSerializerModifier {
        @Override
        public List<BeanPropertyWriter> changeProperties(SerializationConfig config, BeanDescription beanDesc,
                                                         List<BeanPropertyWriter> beanProperties) {
            return beanProperties
                    .stream()
                    .filter(writer -> {
                        AnnotatedMember member = writer.getMember();
                        boolean fieldAnnotated =
                                member instanceof AnnotatedField && member.hasAnnotation(Sensitive.class);
                        boolean methodAnnotated =
                                member instanceof AnnotatedMethod && member.hasAnnotation(Sensitive.class);
                        return !fieldAnnotated && !methodAnnotated;
                    })
                    .collect(Collectors.toList());
        }
    }
}
