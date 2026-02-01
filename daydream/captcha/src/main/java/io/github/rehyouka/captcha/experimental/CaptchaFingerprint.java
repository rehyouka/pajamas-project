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

package io.github.rehyouka.captcha.experimental;

import java.io.Serial;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CaptchaFingerprint implements Serializable {
    @Serial
    private static final long serialVersionUID = -6531589806572525030L;
    private String id;
    private Long timestamp;
    private String puzzle;
    private String solution;

    public CaptchaFingerprint(String id, Long timestamp, String text) {
        this.id = id;
        this.timestamp = timestamp;
        this.puzzle = text;
        this.solution = text;
    }
}