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

import java.time.Duration;
import java.util.Date;
import java.util.Map;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.annotation.JsonProperty;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.annotation.JsonDeserialize;

public class WMJsonMapperTest {

    @Test
    public void writesAcronymPropertiesAsJackson2Did() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        assertEquals("{\"id\":1,\"name\":\"n\",\"url\":\"u\"}", mapper.writeValueAsString(new Sample()));
    }

    @Test
    public void readsAcronymPropertiesAsJackson2Did() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        Sample sample = mapper.readValue("{\"url\":\"x\",\"id\":7}", Sample.class);

        assertEquals("x", sample.getURL());
        assertEquals(7, sample.getID());
    }

    @Test
    public void writesDatesAsEpochMillis() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        assertEquals("{\"created\":1700000000000}", mapper.writeValueAsString(Map.of("created", new Date(1700000000000L))));
    }

    @Test
    public void writesDurationsAsSecondsAsJackson2Did() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        assertEquals("{\"timeout\":90.500000000}", mapper.writeValueAsString(Map.of("timeout", Duration.ofMillis(90500))));
    }

    @Test
    public void readsDurationsAsSecondsOrIsoText() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        assertEquals(Duration.ofMillis(90500), mapper.readValue("90.5", Duration.class));
        assertEquals(Duration.ofMillis(90500), mapper.readValue("\"PT1M30.5S\"", Duration.class));
    }

    @Test
    public void readsBuilderAcronymPropertiesAsJackson2Did() {
        ObjectMapper mapper = WMJsonMapper.builder().build();

        assertEquals("x", mapper.readValue("{\"url\":\"x\"}", Built.class).url);
    }

    @JsonDeserialize(builder = Built.Builder.class)
    public static class Built {

        private final String url;

        private Built(String url) {
            this.url = url;
        }

        public static class Builder {

            private String url;

            @JsonProperty("url")
            public Builder withURL(String url) {
                this.url = url;
                return this;
            }

            public Built build() {
                return new Built(url);
            }
        }
    }

    public static class Sample {

        private String url = "u";

        private int id = 1;

        private String name = "n";

        @JsonProperty("url")
        public String getURL() {
            return url;
        }

        public void setURL(String url) {
            this.url = url;
        }

        @JsonProperty("id")
        public int getID() {
            return id;
        }

        public void setID(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }
    }
}
