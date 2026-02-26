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

package io.github.rehyouka.auth.api;

import com.fasterxml.jackson.core.JsonProcessingException;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import io.github.rehyouka.auth.entities.EndpointEntity;
import io.github.rehyouka.auth.entities.RoleEntity;
import io.github.rehyouka.auth.entities.UserDetailsEntity;
import io.github.rehyouka.auth.entities.UserEntity;
import io.github.rehyouka.auth.ex.UserDetailsException;
import io.github.rehyouka.auth.utils.ObjectUtil;
import io.github.rehyouka.pillow.api.Sensitive;
import io.github.rehyouka.pillow.utils.JsonUtil;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import lombok.Data;

/**
 * @author william
 * @since 2024/12/22
 */
@Data
public class PajamasUserDetails implements UserDetails {
    @Serial
    private static final long serialVersionUID = -6599081459282571184L;

    private UserEntity userEntity;
    private List<RoleEntity> roleEntities;
    private List<EndpointEntity> endpointEntities;

    public PajamasUserDetails(@Nullable UserEntity userEntity, @Nullable List<RoleEntity> roleEntities,
                              @Nullable List<EndpointEntity> endpointEntities) {
        this.userEntity = userEntity;
        this.roleEntities = CollectionUtils.isNotEmpty(roleEntities) ? roleEntities : Collections.emptyList();
        this.endpointEntities = CollectionUtils.isNotEmpty(endpointEntities) ? endpointEntities :
                Collections.emptyList();
    }

    public PajamasUserDetails() {
        this(null, null, null);
    }

    @Nonnull
    public static PajamasUserDetails current() {
        SecurityContext context = SecurityContextHolder.getContextHolderStrategy().getContext();
        Authentication authentication = context.getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UserDetailsException("authentication is missed to authenticated.");
        }
        if (!(authentication.getPrincipal() instanceof PajamasUserDetails userDetails)) {
            throw new UserDetailsException("authentication.principal is not a PajamasUserDetails");
        }
        return userDetails;
    }

    public static Long currentUserId() {
        return current().getUserEntity().getId();
    }

    @Nullable
    public static PajamasUserDetails ofEntity(@Nullable UserDetailsEntity entity) {
        if (entity == null) {
            return null;
        }

        UserEntity userEntity = UserEntity
                .builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .password(entity.getPassword())
                .email(entity.getEmail())
                .avatar(entity.getAvatar())
                .status(entity.getStatus())
                .del(entity.getDel())
                .build();

        List<RoleEntity> roleEntities = Collections.emptyList();
        if (StringUtils.isNotBlank(entity.getRoles())) {
            try {
                roleEntities = JsonUtil
                        .objectifyList(entity.getRoles(), RoleEntity.class)
                        .stream()
                        .filter(aEntity -> aEntity != null && aEntity.getId() != null)
                        .toList();
            } catch (JsonProcessingException jpe) {
                throw new IllegalStateException("Fail to convert to List<RoleEntity>", jpe);
            }
        }

        List<EndpointEntity> endpointEntities = Collections.emptyList();
        if (StringUtils.isNotBlank(entity.getEndpoints())) {
            try {
                endpointEntities = JsonUtil
                        .objectifyList(entity.getEndpoints(), EndpointEntity.class)
                        .stream()
                        .filter(aEntity -> aEntity != null && aEntity.getId() != null)
                        .toList();
            } catch (JsonProcessingException jpe) {
                throw new IllegalStateException("Fail to convert to List<EndpointEntity>", jpe);
            }
        }

        return new PajamasUserDetails(userEntity, roleEntities, endpointEntities);
    }

    @Sensitive
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return ObjectUtil.getOrEmpty(this.roleEntities);
    }

    @Sensitive
    @Override
    public String getPassword() {
        return this.userEntity.getPassword();
    }

    @Override
    public String getUsername() {
        return this.userEntity.getUsername();
    }

    @Sensitive
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Sensitive
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Sensitive
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Sensitive
    @Override
    public boolean isEnabled() {
        return this.userEntity.getDel() == 0 && this.userEntity.getStatus() == 0;
    }
}
