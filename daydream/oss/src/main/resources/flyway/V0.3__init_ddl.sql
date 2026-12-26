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

-- create schema
CREATE SCHEMA PAJAMAS_OSS;
    
-- create table objects
create table PAJAMAS_OSS.T_OBJECTS
(
    ID             BIGINT auto_increment,
    CREATE_USER_ID BIGINT                not null,
    CREATE_DATE    TIMESTAMP             not null,
    UPDATE_USER_ID BIGINT                not null,
    UPDATE_DATE    TIMESTAMP             not null,
    DEL            BIGINT                not null,
    DEL_DATE       TIMESTAMP,
    VER            INTEGER               not null,

    KEY            VARCHAR(36) 			 not null	default RANDOM_UUID(),
    NAME		   VARCHAR(256)	         not null,
    EXTENSION	   VARCHAR(16)	         ,
    SIZE		   BIGINT                not null,

--	GROUP_ID	   BIGINT                not null,
--	ACCESS_CONTROL INT 					 not null,

    constraint PK_T_OBJECTS_ID primary key (ID),
    constraint UK_T_OBJECTS_KEY unique (DEL, KEY)
);
comment on table PAJAMAS_OSS.T_OBJECTS is 'storage resource objects';
comment on column PAJAMAS_OSS.T_OBJECTS.KEY is 'unique identifier of object';
comment on column PAJAMAS_OSS.T_OBJECTS.NAME is 'object name without extension';
comment on column PAJAMAS_OSS.T_OBJECTS.EXTENSION is 'object extension';
comment on column PAJAMAS_OSS.T_OBJECTS.SIZE is 'object size';