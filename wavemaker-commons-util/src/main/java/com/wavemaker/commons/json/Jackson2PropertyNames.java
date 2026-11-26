/*******************************************************************************
 * Copyright (C) 2026 WaveMaker, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ******************************************************************************/
package com.wavemaker.commons.json;

public final class Jackson2PropertyNames {

    private Jackson2PropertyNames() {
    }

    public static String fromAccessorSuffix(String suffix) {
        StringBuilder name = new StringBuilder(suffix.length());
        for (int i = 0; i < suffix.length(); i++) {
            char c = suffix.charAt(i);
            char lower = Character.toLowerCase(c);
            if (c == lower) {
                return name.append(suffix, i, suffix.length()).toString();
            }
            name.append(lower);
        }
        return name.toString();
    }
}
