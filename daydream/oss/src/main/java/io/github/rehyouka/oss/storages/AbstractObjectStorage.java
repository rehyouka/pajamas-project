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

package io.github.rehyouka.oss.storages;

import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

import io.github.rehyouka.oss.api.ObjectStorage;
import io.github.rehyouka.oss.entities.ObjectEntity;
import io.github.rehyouka.oss.ex.PajamasOssCreationException;
import io.github.rehyouka.oss.ex.PajamasOssNotFoundException;
import io.github.rehyouka.oss.ex.PajamasOssStorageInitializationException;
import io.github.rehyouka.oss.ex.PajamasOssUpdateException;
import io.github.rehyouka.oss.repos.ObjectsRepo;
import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2026/12/24
 */
public abstract class AbstractObjectStorage implements ObjectStorage {
    private final ObjectsRepo repo;

    public AbstractObjectStorage(ObjectsRepo repo) throws PajamasOssStorageInitializationException {
        this.repo = Objects.requireNonNull(repo);
    }

    @Override
    public ObjectEntity save(String key, InputStream inputStream) throws IOException, PajamasOssNotFoundException,
            PajamasOssCreationException, PajamasOssUpdateException {
        if (StringUtils.isNotBlank(key)) {
            ObjectEntity entity = this.repo.findByKey(key);
            if (!this.isActiveEntity(entity)) {
                throw new PajamasOssNotFoundException(key);
            }
            entity = this.doUpdate(entity, inputStream);
            return this.repo.save(entity);
        } else {
            ObjectEntity entity = this.doCreate(inputStream);
            return this.repo.save(entity);
        }
    }

    @Nullable
    @Override
    public InputStream get(String key) throws IOException {
        ObjectEntity entity = StringUtils.isNotBlank(key) ? this.repo.findByKey(key) : null;
        return this.isActiveEntity(entity) ? this.doGet(entity) : null;
    }

    @Override
    public ObjectEntity remove(String key) throws IOException, PajamasOssNotFoundException {
        ObjectEntity entity = StringUtils.isNotBlank(key) ? this.repo.findByKey(key) : null;
        if (!this.isActiveEntity(entity)) {
            throw new PajamasOssNotFoundException(key);
        }
        this.doRemove(entity);
        this.repo.deleteByIdSoftly(entity.getId());
        return entity;
    }

    @Override
    public boolean exists(String key) throws IOException {
        ObjectEntity entity = StringUtils.isNotBlank(key) ? this.repo.findByKey(key) : null;
        return this.isActiveEntity(entity) && this.doExists(entity);
    }

    protected abstract ObjectEntity doCreate(InputStream inputStream) throws IOException, PajamasOssCreationException;

    protected abstract ObjectEntity doUpdate(ObjectEntity entity, InputStream inputStream) throws IOException,
            PajamasOssUpdateException;

    protected abstract InputStream doGet(ObjectEntity entity) throws IOException;

    protected abstract void doRemove(ObjectEntity entity) throws IOException;

    protected abstract boolean doExists(ObjectEntity entity) throws IOException;

    private boolean isActiveEntity(ObjectEntity entity) {
        return entity != null && entity.isActive();
    }
}
