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

package io.github.rehyouka.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

import io.github.rehyouka.scheduling.params.CronTaskParam;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * @author william
 * @since 2026/12/31
 */
@ConfigurationProperties(prefix = "io.github.rehyouka.scheduling")
@RefreshScope
@Validated
@Data
public class PajamasSchedulingProperties {
    private boolean enabled = true;
    @Valid
    private Scheduler scheduler = new Scheduler();
    private Registrar registrar = new Registrar();
    @Valid
    private List<CronTaskParam> taskParams = new ArrayList<>();

    @Data
    public static class Scheduler {
        private boolean enabled = true;
        private String threadNamePrefix = "pajamas-scheduler-task-";
        @Min(1)
        private int poolSize = 4;
        private boolean awaitTermination = true;
        @Min(0)
        private int awaitTerminationInSec = 30;
        private boolean removeOnCancelPolicy = true;
    }

    @Data
    public static class Registrar {
        private boolean enabled = true;
        private boolean interruptOnUnregister = false;
    }

}
