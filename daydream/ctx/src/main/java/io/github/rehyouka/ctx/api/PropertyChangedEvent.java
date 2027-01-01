/*
 * Copyright 2027 the original author or authors.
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

package io.github.rehyouka.ctx.api;

import java.util.EventObject;

import io.github.rehyouka.ctx.property.ListenablePropertyRegistry;
import lombok.Getter;

/**
 * @author william
 * @since 2026/12/31
 */
@Getter
public class PropertyChangedEvent extends EventObject {
    private final ListenablePropertyRegistry.Registration registration;

    public PropertyChangedEvent(Object source, ListenablePropertyRegistry.Registration registration) {
        super(source);
        this.registration = registration;
    }

    @Override
    public String toString() {
        return "PropertyChangedEvent{" +
                "registration=" + this.registration +
                '}';
    }
}
