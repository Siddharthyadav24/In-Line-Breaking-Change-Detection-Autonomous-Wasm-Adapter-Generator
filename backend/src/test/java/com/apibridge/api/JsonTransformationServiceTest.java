package com.apibridge.api;

import com.apibridge.api.service.JsonTransformationService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JsonTransformationServiceTest {
    @Test void mapsLegacyPayload() throws Exception {
        var output = new JsonTransformationService().transform("{\"fullName\":\"Ada\",\"age\":42}");
        assertTrue(output.contains("displayName")); assertTrue(output.contains("\"42\"")); assertTrue(output.contains("email"));
    }
}