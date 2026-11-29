package tn.merghni.client.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.merghni.client.api.dto.ChatbotRequest;
import tn.merghni.client.api.dto.ChatbotResponse;
import tn.merghni.client.domain.ChatbotConfig;
import tn.merghni.client.domain.Conversation;
import tn.merghni.client.repository.ChatbotConfigRepository;
import tn.merghni.client.repository.ConversationRepository;
import tn.merghni.client.sharedstub.domain.ClientProfile;
import tn.merghni.client.sharedstub.domain.ServiceOffering;
import tn.merghni.client.sharedstub.repository.ClientProfileRepository;
import tn.merghni.client.sharedstub.repository.ServiceOfferingRepository;

@Service
public class ChatbotService {
    private final ContentModerationService moderation;
    private final ServiceCatalogService catalog;
    private final ServiceOfferingRepository services;
    private final ClientProfileRepository clients;
    private final ChatbotConfigRepository chatbots;
    private final ConversationRepository conversations;
    private final ModerationIncidentService moderationIncidents;

    public ChatbotService(
            ContentModerationService moderation,
            ServiceCatalogService catalog,
            ServiceOfferingRepository services,
            ClientProfileRepository clients,
            ChatbotConfigRepository chatbots,
            ConversationRepository conversations,
            ModerationIncidentService moderationIncidents) {
        this.moderation = moderation;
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
        String category = suggestedCategory(message, request.locale());
        List<tn.merghni.client.api.dto.ServiceCardResponse> recommendations = category == null
                ? List.of()
                : catalog.search(category, null, true, null, "relevance", null, null, null);
        return new ChatbotResponse(
                replyFor(message, category, request.locale()),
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

    private ChatbotConfig createChatbot(String locale) {
        ChatbotConfig chatbot = new ChatbotConfig();
        chatbot.setLocale(locale);
        chatbot.setName(locale.equals("ar") ? "مساعد مرقني" : "Assistant Merghni");
        return chatbots.save(chatbot);
    }

    private String suggestedCategory(String message, String locale) {
        if (locale.equals("ar")) {
            if (message.contains("سباك") || message.contains("أنبوب")) {
                return "Plomberie";
            }
            if (message.contains("كهرب")) {
                return "Électricité";
            }
            if (message.contains("تنظيف")) {
                return "Nettoyage";
            }
        } else {
            if (message.contains("plomb") || message.contains("tuyau")) {
                return "Plomberie";
            }
            if (message.contains("électric") || message.contains("electric")) {
                return "Électricité";
            }
            if (message.contains("ménag") || message.contains("nettoy")) {
                return "Nettoyage";
            }
        }
        return null;
    }

    private String replyFor(String message, String category, String locale) {
        if (locale.equals("ar")) {
            if (message.contains("حجز") || message.contains("موعد")) {
                return "اختر خدمة متاحة ثم أرسل طلب الحجز؛ ستصلك إشعارات عند تحديث الحالة.";
            }
            return category == null
                    ? "أخبرني بنوع الخدمة والمنطقة لمساعدتك في العثور على مقدم خدمة مناسب."
                    : "وجدت فئة مناسبة. يمكنك مراجعة الخدمات المقترحة أدناه.";
        }
        if (message.contains("réserv") || message.contains("rendez-vous")) {
            return "Choisissez un service disponible puis envoyez une demande; vous recevrez une notification à chaque changement d'état.";
        }
        return category == null
                ? "Indiquez le type de service et votre zone pour recevoir une orientation."
                : "Cette catégorie semble correspondre. Consultez les services proposés ci-dessous.";
    }
}
