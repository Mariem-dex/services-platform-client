package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.ChatbotRequest;
import tn.services.client.api.dto.ChatbotResponse;
import tn.services.client.service.ChatbotService;

@RestController
@RequestMapping("/api/chatbot")
@Tag(name = "Predefined chatbot")
public class ChatbotController {
    private final ChatbotService chatbot;

    public ChatbotController(ChatbotService chatbot) {
        this.chatbot = chatbot;
    }

    @PostMapping("/messages")
    @Operation(summary = "Orient a visitor or client using predefined French/Arabic answers and service suggestions")
    public ChatbotResponse respond(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ChatbotRequest request) {
        return chatbot.respond(userId, request);
    }
}
