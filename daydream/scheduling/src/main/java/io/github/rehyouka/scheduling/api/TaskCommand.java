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

package io.github.rehyouka.scheduling.api;

import io.github.rehyouka.scheduling.ex.ParamRetrievalException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2026/12/29
 */
public interface TaskCommand<P extends TaskParam, R extends TaskResult> {
    /**
     * @author william
     * @since 2026/12/29
     */
    default void execute() {
        P param = null;
        R result = null;
        try {
            param = this.retrieve();
            result = this.doExecute(param);
            this.onSuccess(param, result);
        } catch (Exception ex) {
            this.onFailure(param, result, ex);
        } finally {
            this.onComplete(param, result);
        }
    }

    /**
     * @param param param
     * @return R
     * @author william
     * @since 2026/12/29
     */
    @Nullable
    R doExecute(@Nullable P param) throws Exception;

    /**
     * @return P
     * @author william
     * @since 2026/12/29
     */
    @Nullable
    P retrieve() throws ParamRetrievalException;

    /**
     * @param param  param
     * @param result result
     * @author william
     * @since 2026/12/29
     */
    void onSuccess(@Nullable P param, @Nullable R result);

    /**
     * @param param  param
     * @param result result
     * @param cause  cause
     * @author william
     * @since 2026/12/29
     */
    void onFailure(@Nullable P param, @Nullable R result, @Nonnull Throwable cause);

    /**
     * @param result result
     * @author william
     * @since 2026/12/29
     */
    void onComplete(@Nullable P param, @Nullable R result);
}
