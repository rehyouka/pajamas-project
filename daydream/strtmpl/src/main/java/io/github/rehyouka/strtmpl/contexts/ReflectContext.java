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

package io.github.rehyouka.strtmpl.contexts;

import java.lang.reflect.Method;

import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/3/25
 */
public class ReflectContext extends MapContext {
    public static final String METHOD_NAME = "_methodName";
    public static final String CLASS_NAME = "_className";

    public ReflectContext loadMethodName(@Nullable Method aMethod) {
        if (aMethod != null) {
            this.put(METHOD_NAME, aMethod.getName());
        }
        return this;
    }

    public ReflectContext loadClassName(@Nullable Class<?> aClass) {
        if (aClass != null) {
            this.put(CLASS_NAME, aClass.getName());
        }
        return this;
    }
}
