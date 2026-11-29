package tn.services.client;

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
import java.time.LocalTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClientFlowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserAccountRepository userAccounts;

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

        String pendingId = createAppointment(clientToken, serviceId, appointmentTime(false));
        mockMvc.perform(get("/api/client/appointments/{id}", pendingId)
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pendingId))
                .andExpect(jsonPath("$.status").value("PENDING"));
        mockMvc.perform(patch("/api/client/appointments/{id}/cancel", pendingId)
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        String acceptedId = createAppointment(clientToken, serviceId, appointmentTime(false));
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

        String earlyAcceptedId = createAppointment(clientToken, serviceId, appointmentTime(true));
        mockMvc.perform(patch("/api/shared-stub/provider/appointments/{id}/status", earlyAcceptedId)
                        .header("Authorization", "Bearer " + providerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/client/appointments/{id}/cancel", earlyAcceptedId)
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        JsonNode notifications = objectMapper.readTree(mockMvc.perform(get("/api/client/notifications")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        assertThat(notifications.size()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void clientRoleAndAccountStatusAreEnforcedByTheApi() throws Exception {
        ApprovedClient client = createApprovedClient("role-check");
        String clientToken = client.token();
        String providerToken = login("provider@example.test", "local-demo-provider-password");
        String adminToken = login("admin@example.test", "local-demo-admin-password");

        mockMvc.perform(get("/api/client/appointments"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/client/appointments")
                        .header("Authorization", "Bearer " + providerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/client/appointments")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk());

        var account = userAccounts.findById(client.userId()).orElseThrow();
        account.setAccountStatus(AccountStatus.SUSPENDED);
        userAccounts.saveAndFlush(account);

        mockMvc.perform(get("/api/client/appointments")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/client/reviews")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appointmentId":"missing","rating":5,"comment":"Good service"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reviewsRequireCompletedServiceAndConfiguredTermsAreBlocked() throws Exception {
        String clientToken = createApprovedClient("review-rules").token();
        String providerToken = login("provider@example.test", "local-demo-provider-password");
        JsonNode services = objectMapper.readTree(mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        String serviceId = services.get(0).get("id").asText();

        String appointmentId = createAppointment(clientToken, serviceId, appointmentTime(false));
        mockMvc.perform(post("/api/client/reviews")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appointmentId":"%s","rating":5,"comment":"A useful review"}
                                """.formatted(appointmentId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SERVICE_NOT_COMPLETED"));

        changeAppointmentStatus(providerToken, appointmentId, "ACCEPTED");
        changeAppointmentStatus(providerToken, appointmentId, "COMPLETED");
        mockMvc.perform(post("/api/client/reviews")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appointmentId":"%s","rating":5,"comment":"A useful review"}
                                """.formatted(appointmentId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.published").value(true));

        String blockedId = createAppointment(clientToken, serviceId, appointmentTime(true));
        changeAppointmentStatus(providerToken, blockedId, "ACCEPTED");
        changeAppointmentStatus(providerToken, blockedId, "COMPLETED");
        mockMvc.perform(post("/api/client/reviews")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"appointmentId":"%s","rating":4,"comment":"badword in this review"}
                                """.formatted(blockedId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.published").value(false))
                .andExpect(jsonPath("$.moderationIncidentId").isNotEmpty());
        mockMvc.perform(get("/api/client/reviews")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].appointmentId").value(appointmentId));
    }

    @Test
    void providerDetailsAndProviderServiceFilterReturnOnlyMatchingProviderData() throws Exception {
        JsonNode services = objectMapper.readTree(mockMvc.perform(get("/api/services"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
        String providerId = services.get(0).get("providerId").asText();

        mockMvc.perform(get("/api/providers/{id}", providerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(providerId))
                .andExpect(jsonPath("$.name").isNotEmpty());
        mockMvc.perform(get("/api/services").param("providerId", providerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].providerId").value(providerId));
    }

    @Test
    void logoutRevokesTheCurrentBearerToken() throws Exception {
        String clientToken = createApprovedClient("logout").token();

        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + clientToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void chatbotRecommendsAvailableServicesForDetectedCategoryAndZone() throws Exception {
        mockMvc.perform(post("/api/chatbot/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"Je cherche un plombier à Tunis","locale":"fr"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestedCategory").value("Plomberie"))
                .andExpect(jsonPath("$.services[0].zone").value("Tunis"))
                .andExpect(jsonPath("$.services[0].available").value(true));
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

    /**
     * Returns an Instant within a known provider availability window (08:00–18:00 UTC,
     * seeded daily for 14 days from today). Deterministic and independent of execution hour.
     *
     * @param atLeast24Hours if true, ensures the time is at least 24 hours in the future
     */
    private Instant appointmentTime(boolean atLeast24Hours) {
        Instant now = Instant.now();
        LocalDate today = now.atZone(ZoneOffset.UTC).toLocalDate();
        LocalTime noon = LocalTime.of(12, 0);
        LocalTime morning = LocalTime.of(8, 0);

        Instant candidate = today.atTime(noon).toInstant(ZoneOffset.UTC);
        if (!candidate.isAfter(now)) {
            candidate = today.plusDays(1).atTime(morning).toInstant(ZoneOffset.UTC);
        }

        if (atLeast24Hours) {
            candidate = today.plusDays(2).atTime(noon).toInstant(ZoneOffset.UTC);
        }

        return candidate;
    }

    private String createAppointment(String token, String serviceId, Instant scheduledAt) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/client/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"serviceId":"%s","scheduledAt":"%s"}
                                """.formatted(serviceId, scheduledAt)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
    }

    private ApprovedClient createApprovedClient(String label) throws Exception {
        String email = label + "-" + System.nanoTime() + "@example.test";
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Client","email":"%s","password":"ClientPass123!","accountType":"CLIENT"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn();
        String userId = objectMapper.readTree(registration.getResponse().getContentAsString())
                .get("userId").asText();
        String adminToken = login("admin@example.test", "local-demo-admin-password");
        mockMvc.perform(patch("/api/shared-stub/registrations/{userId}/decision", userId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"approved\":true}"))
                .andExpect(status().isOk());
        return new ApprovedClient(userId, email, login(email, "ClientPass123!"));
    }

    private record ApprovedClient(String userId, String email, String token) {
    }

    private void changeAppointmentStatus(String providerToken, String appointmentId, String statusValue)
            throws Exception {
        mockMvc.perform(patch("/api/shared-stub/provider/appointments/{id}/status", appointmentId)
                        .header("Authorization", "Bearer " + providerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"%s\"}".formatted(statusValue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(statusValue));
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
