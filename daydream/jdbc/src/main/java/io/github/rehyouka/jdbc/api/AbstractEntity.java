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

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import io.github.rehyouka.jdbc.ex.PajamasEntitySoftDeletionException;
import io.github.rehyouka.jdbc.ex.PajamasRepoConcurrentModifyException;
import io.github.rehyouka.jdbc.jpa.PrePersistEntityListener;
import io.github.rehyouka.pillow.api.Sensitive;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author william
 * @since 2023/12/28
 */
@MappedSuperclass
@EntityListeners({AuditingEntityListener.class, PrePersistEntityListener.class})
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Data
public abstract class AbstractEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = -2991897564623913674L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Sensitive
    private Long id;
    @CreatedDate
    @Sensitive
    private Date createDate;
    @CreatedBy
    @Sensitive
    private Long createUserId;
    @LastModifiedDate
    @Sensitive
    private Date updateDate;
    @LastModifiedBy
    @Sensitive
    private Long updateUserId;
    @Sensitive
    @Builder.Default
    private Long del = PrePersistEntityListener.DEL_DEFAULT;
    @Sensitive
    @Builder.Default
    private Date delDate;
    @Version
    @Sensitive
    @Builder.Default
    private Integer ver = PrePersistEntityListener.VER_DEFAULT;

    public void deleteSoftly(@Nullable Date delDate) {
        if (this.id == null) {
            throw PajamasEntitySoftDeletionException.idRequired();
        }
        if (this.del != 0L) {
            throw new PajamasRepoConcurrentModifyException("");
        }
        this.setDel(this.id);
        this.setDelDate(delDate != null ? delDate : new Date());
    }

    public void deleteSoftly() {
        this.deleteSoftly(null);
    }

    public boolean isActive() {
        return this.id != null && this.del == 0L;
    }
}
