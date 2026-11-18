/*******************************************************************************
 * Copyright (C) 2022-2023 WaveMaker, Inc.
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
package com.wavemaker.commons.auth.oauth2.extractors;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class AccessTokenResponseExtractorTest {

    private final AccessTokenResponseExtractor extractor = new AccessTokenResponseExtractor();

    @Test
    public void readsAStringAccessToken() {
        assertEquals("abc", extract("{\"access_token\":\"abc\"}"));
    }

    @Test
    public void readsANumericAccessToken() {
        assertEquals("12345", extract("{\"access_token\":12345}"));
    }

    @Test
    public void readsAnAccessTokenInsideAnObject() {
        assertEquals("abc", extract("{\"access_token\":{\"token\":\"abc\"}}"));
    }

    @Test
    public void returnsNullForANullAccessToken() {
        assertNull(extract("{\"access_token\":null}"));
    }

    private String extract(String responseBody) {
        return extractor.getAccessToken(new AccessTokenRequestContext(MediaType.APPLICATION_JSON, "http://localhost/token", responseBody));
    }
}
