package com.apibridge.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AnalysisControllerIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void demoAnalysisReturnsFourExpectedFindings() throws Exception {
        mockMvc.perform(post("/api/analyses/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.changes.length()").value(4))
                .andExpect(jsonPath("$.changes[?(@.changeType == 'FIELD_RENAMED')]").isNotEmpty())
                .andExpect(jsonPath("$.changes[?(@.changeType == 'TYPE_CHANGED')]").isNotEmpty())
                .andExpect(jsonPath("$.changes[?(@.changeType == 'ENUM_VALUE_REMOVED')]").isNotEmpty())
                .andExpect(jsonPath("$.changes[?(@.changeType == 'REQUIRED_FIELD_ADDED')]").isNotEmpty());
    }

    @Test
    void projectHistoryAllowsTheLocalFrontendOrigin() throws Exception {
        mockMvc.perform(post("/api/analyses/demo")).andExpect(status().isOk());

        var projectsResponse = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/projects")
                        .header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andReturn();
        var projects = objectMapper.readTree(projectsResponse.getResponse().getContentAsString());
        String projectId = projects.get(0).get("id").asText();

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/projects/{id}/analyses", projectId)
                        .header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThan(0)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void adapterAndSimulationUseStoredDemoAnalysis() throws Exception {
        var result = mockMvc.perform(post("/api/analyses/demo")).andExpect(status().isOk()).andReturn();
        JsonNode analysis = objectMapper.readTree(result.getResponse().getContentAsString());
        String id = analysis.get("id").asText();

        mockMvc.perform(post("/api/analyses/{id}/adapter", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.javaSource").value(org.hamcrest.Matchers.containsString("LegacyApiAdapter")))
                .andExpect(jsonPath("$.adapterJson").value(org.hamcrest.Matchers.containsString("legacy-api-bridge")))
                .andExpect(jsonPath("$.javaSource").value(org.hamcrest.Matchers.containsString("root.set(\"displayName\"")))
                .andExpect(jsonPath("$.javaSource").value(org.hamcrest.Matchers.containsString("root.put(\"age\"")))
                .andExpect(jsonPath("$.manualReviewCount").value("2"))
                .andExpect(jsonPath("$.limitations").value(org.hamcrest.Matchers.containsString("manual review")))
                .andExpect(jsonPath("$.adapterJson").value(org.hamcrest.Matchers.containsString("manualReviewRequired")));

        mockMvc.perform(post("/api/analyses/{id}/simulate", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"json\":\"{\\\"fullName\\\":\\\"Ada\\\",\\\"age\\\":36}\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.transformedJson").value(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("displayName"),
                        org.hamcrest.Matchers.containsString("\"36\""),
                        org.hamcrest.Matchers.containsString("email"))));
    }

        @Test
        void analysisSurvivesApplicationContextRestart() throws Exception {
                var result = mockMvc.perform(post("/api/analyses/demo")).andExpect(status().isOk()).andReturn();
                String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
                try (ConfigurableApplicationContext restarted = new SpringApplicationBuilder(ApiBridgeApplication.class)
                                .web(WebApplicationType.NONE)
                                .properties("spring.profiles.active=test")
                                .run()) {
                        var service = restarted.getBean(com.apibridge.api.service.AnalysisService.class);
                        org.junit.jupiter.api.Assertions.assertEquals(id, service.get(id).id());
                        org.junit.jupiter.api.Assertions.assertEquals(4, service.get(id).changes().size());
                }
        }
}