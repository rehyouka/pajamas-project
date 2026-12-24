package io.github.rehyouka.oss.storages;

import java.io.IOException;
import java.io.InputStream;

import io.github.rehyouka.oss.api.ObjectStorage;
import io.github.rehyouka.oss.entities.ObjectEntity;
import io.github.rehyouka.oss.repos.ObjectsRepo;
import lombok.RequiredArgsConstructor;

/**
 * @author william
 * @since 2026/12/24
 */
@RequiredArgsConstructor
public abstract class AbstractObjectStorage implements ObjectStorage {
    private final ObjectsRepo repo;

    @Override
    public ObjectEntity save(String id, InputStream inputStream) throws IOException {
        return null;
    }

    @Override
    public InputStream get(String id) throws IOException {
        return null;
    }

    @Override
    public ObjectEntity remove(String id) throws IOException {
        return null;
    }

    @Override
    public boolean exists(String id) throws IOException {
//        return this.repo.fin;
        return false;
    }
}
