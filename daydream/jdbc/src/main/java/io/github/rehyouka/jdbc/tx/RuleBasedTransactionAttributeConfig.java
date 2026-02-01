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

package io.github.rehyouka.jdbc.tx;

import org.springframework.boot.convert.DurationUnit;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author william
 * @see Transactional
 * @see TransactionDefinition
 * @since 2025/5/9
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleBasedTransactionAttributeConfig {
    @Builder.Default
    private Propagation propagation = Propagation.REQUIRED;
    @Builder.Default
    private Isolation isolation = Isolation.DEFAULT;
    @Builder.Default
    @DurationUnit(ChronoUnit.SECONDS)
    private Duration timeout = Duration.ofSeconds(TransactionDefinition.TIMEOUT_DEFAULT);
    @Builder.Default
    private Boolean readOnly = false;
    private String[] matchNames;
    private Class<? extends Throwable>[] rollbackForClasses;
    private Class<? extends Throwable>[] noRollbackForClasses;
}