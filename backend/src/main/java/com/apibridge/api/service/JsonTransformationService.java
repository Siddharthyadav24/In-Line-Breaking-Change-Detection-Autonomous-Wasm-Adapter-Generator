package com.apibridge.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

@Service
public class JsonTransformationService {
    private final ObjectMapper mapper = new ObjectMapper();
    public String transform(String json) throws Exception {
        ObjectNode root = (ObjectNode) mapper.readTree(json);
        if (root.has("fullName")) { root.set("displayName", root.get("fullName")); root.remove("fullName"); }
        if (root.has("age") && root.get("age").isNumber()) root.put("age", root.get("age").asText());
        if (!root.has("email")) root.put("email", "migration@example.com");
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
    }
}