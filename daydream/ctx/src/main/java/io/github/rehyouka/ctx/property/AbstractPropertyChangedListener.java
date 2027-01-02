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

package io.github.rehyouka.ctx.property;

import io.github.rehyouka.ctx.api.PropertyChangedEvent;
import io.github.rehyouka.ctx.api.PropertyChangedListener;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2027/1/1
 */
@RequiredArgsConstructor
@Slf4j
public abstract class AbstractPropertyChangedListener<P> implements PropertyChangedListener {
    @Override
    public void onChanged(@Nonnull PropertyChangedEvent event) {
        log.trace("onChanged() is invoking, event is " + event);
        P previousProperty = this.fetchPreviousProperty();
        log.trace("previousProperty is " + previousProperty);
        P currentProperty = this.fetchCurrentProperty();
        log.trace("currentProperty is " + currentProperty);
        try {
            this.onChanged(previousProperty, currentProperty);
            log.trace("onChanged() invoked, event is " + event);
            this.backupProperty(currentProperty);
        } catch (Exception ex) {
            this.onFailure(event, ex);
        }
    }

    protected abstract void onChanged(@Nullable P previousProperty, @Nullable P currentProperty) throws Exception;

    protected void onFailure(@Nonnull PropertyChangedEvent event, @Nonnull Exception ex) {
        log.error("Failed to perform onChanged(), event is " + event, ex);
    }

    @Nullable
    protected abstract P fetchPreviousProperty();

    @Nullable
    protected abstract P fetchCurrentProperty();

    protected abstract void backupProperty(@Nullable P currentProperty) throws Exception;
}
