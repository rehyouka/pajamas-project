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

package io.github.rehyouka.scheduling.commands;

import java.util.Date;

import io.github.rehyouka.scheduling.api.TaskCommand;
import io.github.rehyouka.scheduling.params.AbstractTaskParam;
import io.github.rehyouka.scheduling.results.AbstractTaskResult;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

/**
 * @author william
 * @since 2026/12/29
 */
@Slf4j
public abstract class AbstractTaskCommand<P extends AbstractTaskParam, R extends AbstractTaskResult> implements TaskCommand<P, R> {
    @Nullable
    @Override
    public R doExecute(@Nonnull P param) throws Exception {
        if (!param.isEnabled()) {
            log.trace(param + " Execution skipped: disabled.");
            return null;
        }
        Date now = new Date();
        if (param.getEffectiveDate() != null && now.before(param.getEffectiveDate())) {
            log.trace(param + " Execution skipped: effective date not reached.");
            return null;
        }
        if (param.getExpirationDate() != null && now.after(param.getExpirationDate())) {
            log.trace(param + " Execution skipped: task had been expired.");
            return null;
        }
        log.trace(param + " start executing.");
        long bgnMs = System.currentTimeMillis();
        R result = this.doExecute0(param);
        long endMs = System.currentTimeMillis();
        if (result != null) {
            result.setCost(endMs - bgnMs);
        }
        return result;
    }

    @Nullable
    protected abstract R doExecute0(@Nonnull P param);

    @Override
    public void onSuccess(@Nonnull P param, @Nullable R result) {
        Long cost = result != null ? result.getCost() : null;
        log.trace(param + " executed successfully" + (cost != null ? "(cost: " + cost + "ms)" : "") + ".");
    }

    @Override
    public void onFailure(@Nonnull P param, @Nullable R result, @Nonnull Throwable cause) {
        log.error(param + " failed to execute.", cause);
    }

    @Override
    public void onComplete(@Nonnull P param, @Nullable R result) {
        log.trace(param + " done to execute.");
    }
}
