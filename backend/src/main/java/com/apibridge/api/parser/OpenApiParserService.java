package com.apibridge.api.parser;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.parser.OpenAPIV3Parser;
import org.springframework.stereotype.Service;

@Service
public class OpenApiParserService {
    public OpenAPI parse(String source) {
        var result = new OpenAPIV3Parser().readContents(source, null, null);
        if (result == null || result.getOpenAPI() == null) {
            var messages = result == null ? "unknown parser error" : String.join("; ", result.getMessages());
            throw new IllegalArgumentException("Invalid OpenAPI document: " + messages);
        }
        return result.getOpenAPI();
    }
}