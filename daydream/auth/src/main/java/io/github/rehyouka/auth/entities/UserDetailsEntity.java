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

package io.github.rehyouka.auth.entities;


import io.github.rehyouka.jdbc.jpa.AbstractJsonArrayAttributeConverter;
import io.github.rehyouka.pillow.api.Sensitive;
import jakarta.persistence.Converter;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * @author william
 * @since 2024/12/23
 */
@Table(name = "V_USER_DETAILS", schema = "PAJAMAS_AUTH")
@Entity
@Data
public class UserDetailsEntity {
    @Id
    @Sensitive
    private Long id;
    private String username;
    @Sensitive
    private String password;
    @Sensitive
    private String email;
    private String avatar;
    @Sensitive
    private Integer status;
    @Sensitive
    private Long del;
    //    @Convert(converter = RoleEntityArrayAttributeConverter.class)
//    @Column(columnDefinition = "CLOB")
    private String roles;
    //    @Convert(converter = EndpointEntityListAttributeConverter.class)
//    @Column(columnDefinition = "CLOB")
    private String endpoints;
}

@Converter
class RoleEntityArrayAttributeConverter extends AbstractJsonArrayAttributeConverter<RoleEntity> {
    RoleEntityArrayAttributeConverter() {
        super(RoleEntity.class);
    }
}

@Converter
class EndpointEntityListAttributeConverter extends AbstractJsonArrayAttributeConverter<EndpointEntity> {
    EndpointEntityListAttributeConverter() {
        super(EndpointEntity.class);
    }
}

