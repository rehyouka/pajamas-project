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

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.interceptor.NameMatchTransactionAttributeSource;
import org.springframework.transaction.interceptor.NoRollbackRuleAttribute;
import org.springframework.transaction.interceptor.RollbackRuleAttribute;
import org.springframework.transaction.interceptor.RuleBasedTransactionAttribute;
import org.springframework.transaction.interceptor.TransactionAttribute;
import org.springframework.transaction.interceptor.TransactionAttributeSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.rehyouka.pillow.configure.AbstractEzBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2025/5/9
 */
public class NameMatchTransactionAttributeSourceBuilder extends AbstractEzBuilder<TransactionAttributeSource> {
    private final transient Map<String, TransactionAttribute> nameMap;

    private NameMatchTransactionAttributeSourceBuilder() {
        this.nameMap = new HashMap<>();
    }

    @Nonnull
    public static NameMatchTransactionAttributeSourceBuilder newBuilder() {
        return new NameMatchTransactionAttributeSourceBuilder();
    }

    public static boolean isValidConfig(@Nullable RuleBasedTransactionAttributeConfig config) {
        if (config != null && ArrayUtils.isNotEmpty(config.getMatchNames())) {
            return Arrays.stream(config.getMatchNames()).allMatch(StringUtils::isNotBlank);
        }
        return false;
    }

    @Nonnull
    private static RuleBasedTransactionAttributeConfig normalizeConfig(
            @Nullable RuleBasedTransactionAttributeConfig config) {
        RuleBasedTransactionAttributeConfig.RuleBasedTransactionAttributeConfigBuilder builder =
                RuleBasedTransactionAttributeConfig.builder();
        if (config != null) {
            if (config.getPropagation() != null) {
                builder.propagation(config.getPropagation());
            }
            if (config.getIsolation() != null) {
                builder.isolation(config.getIsolation());
            }
            if (config.getTimeout() != null) {
                builder.timeout(config.getTimeout());
            }
            if (config.getReadOnly() != null) {
                builder.readOnly(config.getReadOnly());
            }
            if (ArrayUtils.isNotEmpty(config.getMatchNames())) {
                builder.matchNames(Arrays
                        .stream(config.getMatchNames())
                        .filter(StringUtils::isNotBlank)
                        .map(StringUtils::trim)
                        .distinct()
                        .toArray(String[]::new)
                );
            }
            if (ArrayUtils.isNotEmpty(config.getRollbackForClasses())) {
                builder.rollbackForClasses(config.getRollbackForClasses());
            }
            if (ArrayUtils.isNotEmpty(config.getNoRollbackForClasses())) {
                builder.noRollbackForClasses(config.getNoRollbackForClasses());
            }
        }
        return builder.build();
    }

    @Nonnull
    private static List<RollbackRuleAttribute> toRollbackRuleAttributes(
            @Nullable Class<? extends Throwable>[] throwableClasses, boolean isNot) {
        List<RollbackRuleAttribute> rollbackRuleAttributes = new ArrayList<>();
        if (ArrayUtils.isNotEmpty(throwableClasses)) {
            List<Class<? extends Throwable>> classes =
                    Arrays.stream(throwableClasses).filter(Objects::nonNull).distinct().toList();
            if (CollectionUtils.isNotEmpty(classes)) {
                for (Class<? extends Throwable> aClass : classes) {
                    RollbackRuleAttribute rollbackRuleAttribute = isNot ? new RollbackRuleAttribute(aClass) :
                            new NoRollbackRuleAttribute(aClass);
                    rollbackRuleAttributes.add(rollbackRuleAttribute);
                }
            }
        }
        return rollbackRuleAttributes;
    }

    @Override
    protected TransactionAttributeSource internalBuild() {
        NameMatchTransactionAttributeSource source = new NameMatchTransactionAttributeSource();
        if (MapUtils.isNotEmpty(this.nameMap)) {
            source.setNameMap(this.nameMap);
        }
        return source;
    }

    @Nonnull
    public NameMatchTransactionAttributeSourceBuilder addAll(@Nullable Iterable<RuleBasedTransactionAttributeConfig> configs) {
        if (configs != null) {
            for (RuleBasedTransactionAttributeConfig config : configs) {
                this.add(config);
            }
        }
        return this;
    }

    @Nonnull
    public NameMatchTransactionAttributeSourceBuilder addAll(@Nullable RuleBasedTransactionAttributeConfig... configs) {
        if (configs != null) {
            for (RuleBasedTransactionAttributeConfig config : configs) {
                this.add(config);
            }
        }
        return this;
    }

    @Nonnull
    public NameMatchTransactionAttributeSourceBuilder add(@Nullable RuleBasedTransactionAttributeConfig config) {
        RuleBasedTransactionAttributeConfig normalizedConfig = normalizeConfig(config);
        if (isValidConfig(normalizedConfig)) {
            RuleBasedTransactionAttribute attribute = new RuleBasedTransactionAttribute();
            attribute.setPropagationBehavior(normalizedConfig.getPropagation().value());
            attribute.setIsolationLevel(normalizedConfig.getIsolation().value());
            attribute.setTimeout((int) normalizedConfig.getTimeout().toSeconds());
            attribute.setReadOnly(normalizedConfig.getReadOnly());
            List<RollbackRuleAttribute> rollbackRuleAttributes = new ArrayList<>();
            rollbackRuleAttributes.addAll(toRollbackRuleAttributes(normalizedConfig.getRollbackForClasses(), true));
            rollbackRuleAttributes.addAll(toRollbackRuleAttributes(normalizedConfig.getNoRollbackForClasses(), false));
            attribute.setRollbackRules(rollbackRuleAttributes);

            String[] matchNames = normalizedConfig.getMatchNames();
            for (String matchName : matchNames) {
                this.put(matchName, attribute);
            }
        }
        return this;
    }

    @Nonnull
    public NameMatchTransactionAttributeSourceBuilder put(@Nullable String matchName,
                                                          @Nullable TransactionAttribute attribute) {
        if (StringUtils.isNotBlank(matchName) && attribute != null) {
            this.nameMap.put(matchName, attribute);
        }
        return this;
    }

    @Nonnull
    public NameMatchTransactionAttributeSourceBuilder putAll(@Nullable Map<String, TransactionAttribute> nameMap) {
        if (MapUtils.isNotEmpty(nameMap)) {
            this.nameMap.putAll(nameMap);
        }
        return this;
    }

    public interface Customizer extends AbstractEzBuilder.Customizer<TransactionAttributeSource,
            NameMatchTransactionAttributeSourceBuilder> {
    }
}
