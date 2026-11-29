package tn.services.client.service;

import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class PredefinedChatbotResponseProvider implements ChatbotResponseProvider {
    @Override
    public String suggestCategory(String message, String locale) {
        if ("ar".equals(locale)) {
            if (message.contains("سباك") || message.contains("أنبوب")) return "Plomberie";
            if (message.contains("كهرب")) return "Électricité";
            if (message.contains("تنظيف")) return "Nettoyage";
        } else {
            if (message.contains("plomb") || message.contains("tuyau")) return "Plomberie";
            if (message.contains("électric") || message.contains("electric")) return "Électricité";
            if (message.contains("ménag") || message.contains("nettoy")) return "Nettoyage";
        }
        return null;
    }

    @Override
    public String reply(String message, String category, String locale) {
        if ("ar".equals(locale)) {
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
