/*
 * Copyright 2025 the original author or authors.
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

-- create schema
CREATE SCHEMA PAJAMAS_AUTH;
    
-- create table users
create table PAJAMAS_AUTH.T_USERS
(
    ID             BIGINT auto_increment,
    USERNAME       CHARACTER VARYING(36) not null,
    PASSWORD       CHARACTER VARYING(86) not null,
    EMAIL          CHARACTER VARYING(64) not null,
    AVATAR         CHARACTER VARYING(128),
    STATUS         INTEGER               not null,
    DEL            BIGINT                not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER               not null,
    CREATE_USER_ID BIGINT                not null,
    CREATE_DATE    TIMESTAMP             not null,
    UPDATE_USER_ID BIGINT                not null,
    UPDATE_DATE    TIMESTAMP             not null,
    constraint PK_T_USERS primary key (ID),
    constraint UK_T_USERS_EMAIL unique (DEL, EMAIL),
    constraint UK_T_USERS_USERNAME unique (DEL, USERNAME)
);
comment on table PAJAMAS_AUTH.T_USERS is 'only persist static user detail';
comment on column PAJAMAS_AUTH.T_USERS.PASSWORD is 'encoded';
comment on column PAJAMAS_AUTH.T_USERS.STATUS is '0 for enabled 1 for frozen';
comment on column PAJAMAS_AUTH.T_USERS.DEL is 'it will be deleted as setting to its id';
comment on column PAJAMAS_AUTH.T_USERS.VER is 'for optimistic lock';

-- create table roles
create table PAJAMAS_AUTH.T_ROLES
(
    ID             BIGINT auto_increment,
    CODE           CHARACTER VARYING(32) not null,
    NAME           CHARACTER VARYING(32) not null,
    DEL            BIGINT                not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER               not null,
    CREATE_USER_ID BIGINT                not null,
    CREATE_DATE    TIMESTAMP             not null,
    UPDATE_USER_ID BIGINT                not null,
    UPDATE_DATE    TIMESTAMP             not null,
    constraint PK_T_ROLES primary key (ID),
    constraint UK_T_ROLES unique (DEL, CODE)
);
comment on table PAJAMAS_AUTH.T_ROLES is 'only persist static role detail';
comment on column PAJAMAS_AUTH.T_ROLES.DEL is 'it will be deleted as setting to its id';
comment on column PAJAMAS_AUTH.T_ROLES.VER is 'for optimistic lock';

create table PAJAMAS_AUTH.T_ENDPOINTS
-- create table endpoints
(
    ID             BIGINT auto_increment,
    "GROUP"        CHARACTER VARYING(32),
    APP_NAME       CHARACTER VARYING(64),
    PATTERN        CHARACTER VARYING(128) not null,
    METHOD         CHARACTER VARYING(8)   not null,
    DESCRIPTION    CHARACTER VARYING(256),
    DEL            BIGINT                 not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER                not null,
    CREATE_USER_ID BIGINT                 not null,
    CREATE_DATE    TIMESTAMP              not null,
    UPDATE_USER_ID BIGINT                 not null,
    UPDATE_DATE    TIMESTAMP              not null,
    constraint PK_T_ENDPOINTS primary key (ID),
    constraint UK_T_ENDPOINTS unique (DEL, "GROUP", APP_NAME, PATTERN, METHOD)
);
comment on table PAJAMAS_AUTH.T_ENDPOINTS is 'persist endpoints for web services';
comment on column PAJAMAS_AUTH.T_ENDPOINTS.METHOD is 'keep in upper case';
comment on column PAJAMAS_AUTH.T_ENDPOINTS.DEL is 'it will be deleted as setting to its id';
comment on column PAJAMAS_AUTH.T_ENDPOINTS.VER is 'for optimistic lock';

-- create table user-roles
create table PAJAMAS_AUTH.T_USER_ROLES
(
    ID             BIGINT auto_increment,
    USER_ID        BIGINT            not null,
    ROLE_ID        BIGINT            not null,
    DEL            BIGINT            not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER           not null,
    CREATE_USER_ID BIGINT            not null,
    CREATE_DATE    TIMESTAMP         not null,
    UPDATE_USER_ID BIGINT            not null,
    UPDATE_DATE    TIMESTAMP         not null,
    constraint PK_T_USER_ROLES primary key (ID),
    constraint UK_T_USER_ROLES unique (DEL, ROLE_ID, USER_ID)
);
comment on table PAJAMAS_AUTH.T_USER_ROLES is 'binding for user and role';
comment on column PAJAMAS_AUTH.T_USER_ROLES.USER_ID is 'the id of table user';
comment on column PAJAMAS_AUTH.T_USER_ROLES.ROLE_ID is 'the id of table role';
comment on column PAJAMAS_AUTH.T_USER_ROLES.DEL is 'it will be deleted as setting to its id';
comment on column PAJAMAS_AUTH.T_USER_ROLES.VER is 'for optimistic lock';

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

-- create table role-endpoints
create table PAJAMAS_AUTH.T_ROLE_ENDPOINTS
(
    ID             BIGINT auto_increment,
    ROLE_ID        BIGINT            not null,
    ENDPOINT_ID    BIGINT            not null,
    DEL            BIGINT            not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER           not null,
    CREATE_USER_ID BIGINT            not null,
    CREATE_DATE    TIMESTAMP         not null,
    UPDATE_USER_ID BIGINT            not null,
    UPDATE_DATE    TIMESTAMP         not null,
    constraint PK_T_ROLE_ENDPOINTS primary key (ID),
    constraint UK_T_ROLE_ENDPOINTS unique (DEL, ROLE_ID, ENDPOINT_ID)
);
comment on table PAJAMAS_AUTH.T_ROLE_ENDPOINTS is 'binding for user and role';
comment on column PAJAMAS_AUTH.T_ROLE_ENDPOINTS.ROLE_ID is 'the id of table role';
comment on column PAJAMAS_AUTH.T_ROLE_ENDPOINTS.ENDPOINT_ID is 'the id of table endpoint';
comment on column PAJAMAS_AUTH.T_ROLE_ENDPOINTS.DEL is 'it will be deleted as setting to its id';
comment on column PAJAMAS_AUTH.T_ROLE_ENDPOINTS.VER is 'for optimistic lock';

-- create view for UserDetailsService.findByUsername
CREATE VIEW "PAJAMAS_AUTH"."V_USER_DETAILS"
            ("ID", "USERNAME", "PASSWORD", "EMAIL", "AVATAR", "STATUS", "DEL", "ROLES", "ENDPOINTS") AS
SELECT "TU"."ID",
       "TU"."USERNAME",
       "TU"."PASSWORD",
       "TU"."EMAIL",
       "TU"."AVATAR",
       "TU"."STATUS",
       "TU"."DEL",
       JSON_ARRAYAGG(JSON_OBJECT('id': "TR"."ID", 'code': "TR"."CODE"))                                                            AS "ROLES",
       JSON_ARRAYAGG(JSON_OBJECT('id': "TE"."ID", 'group': "TE"."GROUP", 'appName': "TE"."APP_NAME", 'pattern': "TE"."PATTERN", 'method': "TE"."METHOD")) AS "ENDPOINTS"
FROM "PAJAMAS_AUTH"."T_USERS" "TU"
         LEFT OUTER JOIN "PAJAMAS_AUTH"."T_USER_ROLES" "TUR"
                         ON "TU"."ID" = "TUR"."USER_ID" AND ("TUR"."DEL" = CAST(0 AS BIGINT))
         LEFT OUTER JOIN "PAJAMAS_AUTH"."T_ROLES" "TR" ON "TUR"."ROLE_ID" = "TR"."ID" AND ("TR"."DEL" = CAST(0 AS BIGINT))
         LEFT OUTER JOIN "PAJAMAS_AUTH"."T_ROLE_ENDPOINTS" "TRE"
                         ON "TR"."ID" = "TRE"."ROLE_ID" AND ("TRE"."DEL" = CAST(0 AS BIGINT))
         LEFT OUTER JOIN "PAJAMAS_AUTH"."T_ENDPOINTS" "TE"
                         ON "TRE"."ENDPOINT_ID" = "TE"."ID" AND ("TE"."DEL" = CAST(0 AS BIGINT))
WHERE ("TU"."STATUS" = 0)
  AND ("TU"."DEL" = CAST(0 AS BIGINT))
GROUP BY "TU"."ID";