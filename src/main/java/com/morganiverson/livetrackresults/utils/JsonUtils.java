package com.morganiverson.livetrackresults.utils;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class JsonUtils {
    public static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static JsonNode createJsonNodeFromString(String content) {
        return OBJECT_MAPPER.readTree(content);

    }
}
