package tn.services.client.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.dto.ChatbotRequest;
import tn.services.client.api.dto.ChatbotResponse;
import tn.services.client.domain.ChatbotConfig;
import tn.services.client.domain.Conversation;
import tn.services.client.repository.ChatbotConfigRepository;
import tn.services.client.repository.ConversationRepository;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.ServiceOffering;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.ServiceOfferingRepository;

@Service
public class ChatbotService {
    private final ContentModerationService moderation;
    private final ChatbotResponseProvider responses;
    private final ServiceCatalogService catalog;
    private final ServiceOfferingRepository services;
    private final ClientProfileRepository clients;
    private final ChatbotConfigRepository chatbots;
    private final ConversationRepository conversations;
    private final ModerationIncidentService moderationIncidents;

    public ChatbotService(
            ContentModerationService moderation,
            ChatbotResponseProvider responses,
            ServiceCatalogService catalog,
            ServiceOfferingRepository services,
            ClientProfileRepository clients,
            ChatbotConfigRepository chatbots,
            ConversationRepository conversations,
            ModerationIncidentService moderationIncidents) {
        this.moderation = moderation;
        this.responses = responses;
        this.catalog = catalog;
        this.services = services;
        this.clients = clients;
        this.chatbots = chatbots;
        this.conversations = conversations;
        this.moderationIncidents = moderationIncidents;
    }

    @Transactional
    public ChatbotResponse respond(String userId, ChatbotRequest request) {
        String matchedTerm = moderation.matchingTerm(request.message());
        if (matchedTerm != null) {
            String incidentId = recordIncident(userId, matchedTerm);
            return new ChatbotResponse(
                    request.locale().equals("ar")
                            ? "تم حظر الرسالة وفقًا لقواعد المحتوى."
                            : "Votre message a été bloqué par le filtre de contenu configuré.",
                    null, List.of(), true, incidentId);
        }

        ChatbotConfig chatbot = chatbots.findFirstByLocale(request.locale())
                .orElseGet(() -> createChatbot(request.locale()));
        Conversation conversation = new Conversation();
        conversation.setChatbotId(chatbot.getId());
        Optional<ClientProfile> client = userId == null ? Optional.empty() : clients.findByUser_Id(userId);
        client.ifPresent(profile -> conversation.setClientId(profile.getId()));
        conversations.save(conversation);

        String message = request.message().toLowerCase(Locale.ROOT);
        String category = responses.suggestCategory(message, request.locale());
        String zone = suggestedZone(message);
        List<tn.services.client.api.dto.ServiceCardResponse> recommendations = category == null
                ? List.of()
                : catalog.search(category, zone, true, null, "rating", null, null, null);
        return new ChatbotResponse(
                responses.reply(message, category, request.locale()),
                category,
                recommendations.stream().limit(3).toList(),
                false,
                null);
    }

    private String recordIncident(String userId, String term) {
        if (userId == null) {
            return null;
        }
        return moderationIncidents.recordAutomatic(userId, "CHATBOT", "CHATBOT", null, term).getId();
    }

    private String suggestedZone(String message) {
        return services.findAll().stream()
                .map(ServiceOffering::getZone)
                .filter(zone -> zone != null && !zone.isBlank())
                .distinct()
                .filter(zone -> message.contains(zone.toLowerCase(Locale.ROOT)))
                .max(Comparator.comparingInt(String::length))
                .orElse(null);
    }

    private ChatbotConfig createChatbot(String locale) {
        ChatbotConfig chatbot = new ChatbotConfig();
        chatbot.setLocale(locale);
        chatbot.setName(locale.equals("ar") ? "مساعد Services" : "Assistant Services");
        return chatbots.save(chatbot);
    }

}
