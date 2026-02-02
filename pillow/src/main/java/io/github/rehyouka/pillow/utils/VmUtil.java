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

package io.github.rehyouka.pillow.utils;

import jakarta.annotation.Nullable;

/**
 * @author william
 * @since 2024/3/2
 */
public final class VmUtil {
    private VmUtil() {
    }

    public static final String SEPARATOR_LINE = System.lineSeparator();

    public static int getRuntimeCorsNumber() {
        return Runtime.getRuntime().availableProcessors();
    }

    public static String getCurrentThreadName() {
        return Thread.currentThread().getName();
    }

    public static long getCurrentThreadId() {
        return Thread.currentThread().getId();
    }

    public static void onShutdown(@Nullable Runnable runnable) {
        if (runnable != null) {
            Runtime.getRuntime().addShutdownHook(new Thread(runnable));
        }
    }
}
