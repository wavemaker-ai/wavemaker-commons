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
package com.wavemaker.commons.auth.oauth2;

import org.junit.jupiter.api.Test;

import com.wavemaker.commons.json.JSONUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class OAuth2ProviderConfigJsonTest {

    @Test
    public void readsAndWritesThePkceBlock() {
        OAuth2ProviderConfig config = JSONUtils.toObject("{\"providerId\":\"p\",\"oAuth2Pkce\":{\"enabled\":true,\"challengeMethod\":\"S256\"}}",
            OAuth2ProviderConfig.class);

        assertTrue(config.getoAuth2Pkce().isEnabled());
        assertEquals("S256", config.getoAuth2Pkce().getChallengeMethod());
        assertTrue(JSONUtils.toJSON(config, false).contains("\"oAuth2Pkce\":{\"challengeMethod\":\"S256\",\"enabled\":true}"), JSONUtils.toJSON(config, false));
    }

    @Test
    public void keepsTheDefaultChallengeMethod() {
        OAuth2Pkce pkce = JSONUtils.toObject("{\"enabled\":true}", OAuth2Pkce.class);

        assertEquals("", pkce.getChallengeMethod());
    }
}
