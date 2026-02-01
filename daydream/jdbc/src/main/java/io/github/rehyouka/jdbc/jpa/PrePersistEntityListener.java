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

import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Configurable;

import io.github.rehyouka.jdbc.api.AbstractEntity;
import jakarta.persistence.PrePersist;

/**
 * @author william
 * @since 2023/12/6
 */
@Configurable
public class PrePersistEntityListener {
    public static final int VER_DEFAULT = NumberUtils.INTEGER_ZERO;
    public static final long DEL_DEFAULT = NumberUtils.LONG_ZERO;

    @PrePersist
    public void prePersist(Object target) {
        if (target instanceof AbstractEntity entity) {
            entity.setVer(VER_DEFAULT);
            entity.setDel(DEL_DEFAULT);
        }
    }
}
