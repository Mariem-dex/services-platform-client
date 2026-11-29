package tn.merghni.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClientFlowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registrationApprovalBookingCancellationAndNotificationsFollowClientRules() throws Exception {
        String uniqueEmail = "client-" + System.nanoTime() + "@example.test";
        MvcResult registrationResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Test Client",
                                  "email": "%s",
                                  "password": "ClientPass123!",
                                  "accountType": "CLIENT"
                                }
                                """.formatted(uniqueEmail)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_APPROVAL"))
                .andReturn();
        String userId = objectMapper.readTree(registrationResult.getResponse().getContentAsString())
                .get("userId").asText();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(uniqueEmail, "ClientPass123!")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_PENDING_APPROVAL"));

        String adminToken = login("admin@example.test", "local-demo-admin-password");
        mockMvc.perform(patch("/api/shared-stub/registrations/{userId}/decision", userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"approved": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        String clientToken = login(uniqueEmail, "ClientPass123!");
        mockMvc.perform(get("/api/client/profile")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Client"));

        JsonNode services = objectMapper.readTree(mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        String serviceId = services.get(0).get("id").asText();
        mockMvc.perform(post("/api/client/appointments")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceId":"%s","scheduledAt":"%s"}
                                """.formatted(serviceId,
                                LocalDate.now(ZoneOffset.UTC).plusDays(1).atTime(23, 0).toInstant(ZoneOffset.UTC))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PROVIDER_UNAVAILABLE"));

        String pendingId = createAppointment(clientToken, serviceId, Instant.now().plusSeconds(86_400));
        mockMvc.perform(patch("/api/client/appointments/{id}/cancel", pendingId)
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        String acceptedId = createAppointment(clientToken, serviceId, Instant.now().plusSeconds(23 * 3600));
        String providerToken = login("provider@example.test", "local-demo-provider-password");
        mockMvc.perform(patch("/api/shared-stub/provider/appointments/{id}/status", acceptedId)
                        .header("Authorization", "Bearer " + providerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"ACCEPTED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(patch("/api/client/appointments/{id}/cancel", acceptedId)
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CANCELLATION_WINDOW_CLOSED"));

        JsonNode notifications = objectMapper.readTree(mockMvc.perform(get("/api/client/notifications")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(notifications.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void reportsArePersistedAndChangingPasswordInvalidatesExistingTokens() throws Exception {
        String uniqueEmail = "moderation-" + System.nanoTime() + "@example.test";
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Moderation Client",
                                  "email": "%s",
                                  "password": "ClientPass123!",
                                  "accountType": "CLIENT"
                                }
                                """.formatted(uniqueEmail)))
                .andExpect(status().isCreated())
                .andReturn();
        String userId = objectMapper.readTree(registration.getResponse().getContentAsString())
                .get("userId").asText();
        String adminToken = login("admin@example.test", "local-demo-admin-password");
        mockMvc.perform(patch("/api/shared-stub/registrations/{userId}/decision", userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"approved": true}
                                """))
                .andExpect(status().isOk());

        String clientToken = login(uniqueEmail, "ClientPass123!");
        JsonNode services = objectMapper.readTree(mockMvc.perform(get("/api/services")
                        .param("availableOn", LocalDate.now(ZoneOffset.UTC).toString()))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(services).isNotEmpty();
        String providerId = services.get(0).get("providerId").asText();

        mockMvc.perform(post("/api/client/moderation/reports")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"targetType":"PROVIDER","targetId":"%s","details":"Please review this provider listing."}
                                """.formatted(providerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING_REVIEW"));
        mockMvc.perform(get("/api/client/moderation/incidents")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("USER_REPORT"));

        mockMvc.perform(post("/api/client/profile/password")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"ClientPass123!","newPassword":"UpdatedPass123!"}
                                """))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/client/profile")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isUnauthorized());
        login(uniqueEmail, "UpdatedPass123!");
    }

    private String createAppointment(String token, String serviceId, Instant scheduledAt) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/client/appointments")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceId":"%s","scheduledAt":"%s"}
                                """.formatted(serviceId, scheduledAt)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private String login(String identifier, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody(identifier, password)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    private String loginBody(String identifier, String password) {
        try {
            return objectMapper.writeValueAsString(java.util.Map.of(
                    "identifier", identifier,
                    "password", password));
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            throw new IllegalStateException("Could not encode test login request.", exception);
        }
    }
}
