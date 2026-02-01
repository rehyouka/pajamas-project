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

package io.github.rehyouka.captcha.producer;

import io.github.rehyouka.captcha.api.Puzzling;
import io.github.rehyouka.captcha.api.PuzzlingTextProducer;
import jakarta.annotation.Nonnull;

/**
 * @author william
 * @since 2025/1/20
 */
public class PuzzlingConfigurableProducer extends ConfigurableProducer implements Puzzling {
    @Override
    public String createText() {
        throw new UnsupportedOperationException("PuzzlingDelegateProducer is a Puzzling class.");
    }

    @Nonnull
    @Override
    public String puzzle() {
        return ((PuzzlingTextProducer) super.textProducer).puzzle();
    }

    @Nonnull
    @Override
    public String solve(@Nonnull String puzzle) {
        return ((PuzzlingTextProducer) super.textProducer).solve(puzzle);
    }
}
