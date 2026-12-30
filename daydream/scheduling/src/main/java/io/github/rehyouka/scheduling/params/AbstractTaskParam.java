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

package io.github.rehyouka.scheduling.params;

import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.scheduling.Trigger;

import java.time.ZoneId;
import java.util.Date;

import io.github.rehyouka.scheduling.api.TaskParam;
import io.github.rehyouka.scheduling.ex.InvalidParamException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author william
 * @since 2026/12/29
 */
@Data
public abstract class AbstractTaskParam implements TaskParam {
    private boolean enabled = true;
    @NotBlank
    private String taskId;
    @NotBlank
    private String beanName;
    /**
     * If null, the scheduling becomes effective immediately.
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Nullable
    private Date effectiveDate;
    /**
     * If null, the scheduling will not stop.
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Nullable
    private Date expirationDate;
    /**
     * If null, it will be ZoneId.systemDefault();
     */
    @Nullable
    private String zone;

    @Override
    public String toString() {
        return "AbstractTaskParam{taskId='" + taskId + '\'' + ", beanName='" + beanName + '\'' + '}';
    }

    @Nonnull
    public ZoneId determineZoneId() {
        return StringUtils.isNotBlank(this.zone) ? ZoneId.of(this.zone) : ZoneId.systemDefault();
    }

    @Nonnull
    public abstract Trigger toTrigger() throws InvalidParamException;
}
