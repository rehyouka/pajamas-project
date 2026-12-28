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

package io.github.rehyouka.jdbc.api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2023/12/4
 */
@NoRepositoryBean
public interface Repo<T extends AbstractEntity> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    /**
     * @param id id
     * @return java.util.Optional<T>
     * @author william
     * @since 2026/12/28
     */
    @Nonnull
    Optional<T> findActiveEntityById(@Nullable Long id);

    /**
     * @param id id
     * @return int affect-row(0/1)
     * @author william
     * @since 2024/1/21
     */
    int deleteByIdSoftly(@Nullable Long id);

    /**
     * @param ids ids
     * @return int affect-row(0/n)
     * @author william
     * @since 2024/1/21
     */
    int deleteByIdsSoftly(@Nullable Collection<Long> ids);

    /**
     * @return java.util.List<T>
     * @author william
     * @since 2024/12/4
     */
    @Nonnull
    List<T> findAllActiveRecords();

    /**
     * @param ids ids
     * @return java.util.List<T>
     * @author william
     * @since 2024/12/4
     */
    @Nonnull
    List<T> findAllActiveRecordsByIds(@Nullable Collection<Long> ids);
}
