package com.apibridge.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LiveUsersIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper mapper;

    @Test
    void createsAndListsCurrentUser() throws Exception {
        var body = "{\"displayName\":\"Ada Lovelace\",\"age\":\"36\",\"status\":\"active\",\"email\":\"ada@example.com\"}";
        mockMvc.perform(post("/api/v2/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNotEmpty()).andExpect(jsonPath("$.age").value("36"));
        mockMvc.perform(get("/api/v2/users")).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.email == 'ada@example.com')]").isNotEmpty());
    }

    @Test
    void bridgeTransformsAndStoresSuccessfulEvent() throws Exception {
        var body = "{\"fullName\":\"Grace Hopper\",\"age\":85,\"status\":\"active\"}";
        mockMvc.perform(post("/api/bridge/v1/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.displayName").value("Grace Hopper"))
                .andExpect(jsonPath("$.age").value("85")).andExpect(jsonPath("$.email").value("migration@example.com"));
        mockMvc.perform(get("/api/transformation-events")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].outcome").value("SUCCESS"));
    }

    @Test
    void bridgeRejectsRemovedTrialStatusAndAuditsIt() throws Exception {
        var body = "{\"fullName\":\"Legacy User\",\"age\":20,\"status\":\"trial\"}";
        mockMvc.perform(post("/api/bridge/v1/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.code").value("ENUM_VALUE_REMOVED"));
        mockMvc.perform(get("/api/transformation-events")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].outcome").value("REJECTED"));
    }
}
