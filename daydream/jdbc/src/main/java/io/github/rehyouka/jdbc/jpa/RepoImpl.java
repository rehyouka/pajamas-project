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

package io.github.rehyouka.jdbc.jpa;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import io.github.rehyouka.jdbc.api.AbstractEntity;
import io.github.rehyouka.jdbc.api.Repo;
import io.github.rehyouka.jdbc.ex.EntityDeletionFailureException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;

/**
 * @author william
 * @since 2023/12/14
 * <p>
 *        TODO optimize batch operation
 */
@Repository
@Transactional(readOnly = true)
public class RepoImpl<T extends AbstractEntity> extends SimpleJpaRepository<T, Long> implements Repo<T> {
    public RepoImpl(JpaEntityInformation<T, Long> entityInformation, EntityManager entityManager) {
        super(entityInformation, entityManager);
    }

    @Nonnull
    public Optional<T> findActiveEntityById(@Nullable Long id) {
        if (id != null) {
            Specification<T> specification = this.eqIdSpecification(id).and(this.nonDeletedSpecification());
            return this.findOne(specification);
        }
        return Optional.empty();
    }

    @Transactional
    @Override
    public int deleteByIdSoftly(@Nullable Long id) {
        if (id == null) {
            return 0;
        }

        Optional<T> optional = this.findActiveEntityById(id);
        if (optional.isEmpty()) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.optional is not present, id:" + id);
        }
        T entity = optional.get();

        Long del = entity.getDel();
        if (del != null) {
            if (id.equals(del)) {
                throw new EntityDeletionFailureException("deleteByIdSoftly.entity was already deleted(del=id), id:" + id);
            }
            if (!del.equals(PrePersistEntityListener.DEL_DEFAULT)) {
                throw new EntityDeletionFailureException("entity data is not consistent(del!=id), id:" + id);
            }
        }

        entity.setDel(id);
        T res = this.save(entity);
        if (!id.equals(res.getDel())) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.entity deletes fail(id!=del), id:" + id);
        }
        return 1;
    }

    @Override
    public int deleteByIdsSoftly(@Nullable Collection<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return 0;
        }
        Set<Long> effectiveIds = ids
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(ids)) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.effectiveIds is empty");
        }
        if (effectiveIds.size() != ids.size()) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.ids exist null id, effectiveIds.size != ids" +
                    ".size");
        }

        List<T> entities = this.findAllActiveRecords(effectiveIds);
        if (CollectionUtils.isEmpty(entities)) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.effectiveIds is empty");
        }
        if (entities.size() != ids.size()) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.ids exist id not found, entities.size != ids" +
                    ".size");
        }

        entities = entities
                .stream()
                .filter(Objects::nonNull)
                .peek(entity -> entity.setDel(entity.getId()))
                .collect(Collectors.toList());
        entities = this.saveAll(entities);
        boolean delAnyNeId = entities
                .stream()
                .anyMatch(entity -> ObjectUtils.notEqual(entity.getId(), entity.getDel()));
        if (delAnyNeId) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.entities exist any del save fail");
        }
        if (entities.size() != ids.size()) {
            throw new EntityDeletionFailureException("deleteByIdSoftly.entities.size != ids.size");
        }
        return ids.size();
    }

    @Nonnull
    @Override
    public List<T> findAllActiveRecords() {
        return this.findAllActiveRecords(null);
    }

    @Nonnull
    @Override
    public List<T> findAllActiveRecordsByIds(@Nullable Collection<Long> ids) {
        return this.findAllActiveRecords(ids);
    }

    @Nonnull
    private List<T> findAllActiveRecords(@Nullable Collection<Long> ids) {
        Specification<T> specification = this.nonDeletedSpecification();
        if (CollectionUtils.isNotEmpty(ids)) {
            specification = specification.and(this.inIdsSpecification(ids));
        }
        return this.findAll(specification);
    }

    private Specification<T> nonDeletedSpecification() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("del"),
                PrePersistEntityListener.DEL_DEFAULT);
    }

    private Specification<T> inIdsSpecification(@Nullable Collection<Long> ids) {
        Set<Long> distinctIds = new HashSet<>();
        if (CollectionUtils.isNotEmpty(ids)) {
            ids.stream().filter(Objects::nonNull).forEach(distinctIds::add);
        }
        return (root, query, criteriaBuilder) -> criteriaBuilder.in(root.get("id")).value(distinctIds);
    }

    private Specification<T> eqIdSpecification(@Nonnull Long id) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("id"), id);
    }
}
