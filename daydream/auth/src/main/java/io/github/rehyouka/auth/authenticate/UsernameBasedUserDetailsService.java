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

package io.github.rehyouka.auth.authenticate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Objects;

import io.github.rehyouka.auth.api.PajamasUserDetails;
import io.github.rehyouka.auth.entities.UserDetailsEntity;
import io.github.rehyouka.auth.repos.UserDetailsRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * @author william
 * @since 2024/12/22
 */
@Slf4j
@RequiredArgsConstructor
public class UsernameBasedUserDetailsService implements UserDetailsService {
    private final UserDetailsRepo repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (StringUtils.isBlank(username)) {
            throw new UsernameNotFoundException("Username is required");
        }

        UserDetailsEntity entity = this.repo.findByUsername(username);
        log.trace("loadUserByUsername(username=[{}]) entity=[{}]", username, entity);
        if (entity == null) {
            throw new UsernameNotFoundException("loadUserByUsername(username=[" + username +"]) entity not found");
        }

        UserDetails userDetails = PajamasUserDetails.ofEntity(entity);
        log.trace("loadUserByUsername(username=[{}]) userDetails=[{}]", username, userDetails);
        if (userDetails == null) {
            throw new UsernameNotFoundException("loadUserByUsername(username=[" + username +"]) userDetails is null");
        }

        return userDetails;
    }
}
