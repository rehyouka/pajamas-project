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

import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import io.github.rehyouka.oss.entities.ObjectEntity;
import io.github.rehyouka.oss.ex.PajamasOssCreationException;
import io.github.rehyouka.oss.ex.PajamasOssStorageInitializationException;
import io.github.rehyouka.oss.ex.PajamasOssUpdateException;
import io.github.rehyouka.oss.repos.ObjectsRepo;

/**
 * @author william
 * @since 2026/12/24
 */
public class LocalObjectStorage extends AbstractObjectStorage {
    private final Path root;

    public LocalObjectStorage(ObjectsRepo repo, Path root) throws PajamasOssStorageInitializationException {
        super(repo);
        this.root = Objects.requireNonNull(root).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.root);
        } catch (IOException ioe) {
            throw new PajamasOssStorageInitializationException(ioe);
        }
    }

    @Override
    protected ObjectEntity doCreate(InputStream inputStream) throws IOException, PajamasOssCreationException {
        if (inputStream == null) {
            throw new PajamasOssCreationException(HttpStatus.BAD_REQUEST, "inputStream is required.");
        }
        return null;
    }

    @Override
    protected ObjectEntity doUpdate(ObjectEntity entity, InputStream inputStream) throws IOException,
            PajamasOssUpdateException {
        return null;
    }

    @Override
    protected InputStream doGet(ObjectEntity entity) throws IOException {
        return null;
    }

    @Override
    protected void doRemove(ObjectEntity entity) throws IOException {

    }

    @Override
    protected boolean doExists(ObjectEntity entity) throws IOException {
        return false;
    }
}
