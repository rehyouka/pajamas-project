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

import org.apache.commons.lang3.StringUtils;

import java.util.Date;

import io.github.rehyouka.scheduling.api.TaskCommand;
import io.github.rehyouka.scheduling.ex.ParamRetrievalException;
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
    private final P param;
    private final String fullName;

    protected AbstractTaskCommand(@Nullable P param) throws ParamRetrievalException {
        if (param != null && StringUtils.isBlank(param.getName())) {
            throw new ParamRetrievalException("param.name is required!");
        }
        this.param = param;
        this.fullName = "PAJAMAS_TASK[" + StringUtils.firstNonBlank(
                param != null ? param.toString() : StringUtils.EMPTY,
                this.getClass().getName()) + "]";
    }

    protected AbstractTaskCommand() throws ParamRetrievalException {
        this(null);
    }

    @Nullable
    @Override
    public P retrieve() throws ParamRetrievalException {
        return this.param;
    }

    @Nullable
    @Override
    public R doExecute(@Nullable P param) throws Exception {
        if (param != null && !param.isEnabled()) {
            log.trace(this.fullName + " Execution skipped: disabled.");
            return null;
        }
        if (param != null && param.getEffectiveDate() != null && new Date().before(param.getEffectiveDate())) {
            log.trace(this.fullName + " Execution skipped: effective date not reached.");
            return null;
        }
        log.trace(this.fullName + " start executing.");
        long bgnMs = System.currentTimeMillis();
        R result = this.doExecute0(param);
        long endMs = System.currentTimeMillis();
        if (result != null) {
            result.setCost(endMs - bgnMs);
        }
        return result;
    }

    @Nullable
    protected abstract R doExecute0(@Nullable P param);

    @Override
    public void onSuccess(@Nullable P param, @Nullable R result) {
        Long cost = result != null ? result.getCost() : null;
        log.trace(this.fullName + " executed successfully" + ( cost != null ? "(cost: " + cost + "ms)" : "" ) + ".");
    }

    @Override
    public void onFailure(@Nullable P param, @Nullable R result, @Nonnull Throwable cause) {
        log.error(this.fullName + " failed to execute.", cause);
    }

    @Override
    public void onComplete(@Nullable P param, @Nullable R result) {
        log.trace(this.fullName + " done to execute.");
    }
}
