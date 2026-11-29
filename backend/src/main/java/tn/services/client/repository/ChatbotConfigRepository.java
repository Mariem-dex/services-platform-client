package tn.services.client.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.domain.ChatbotConfig;

public interface ChatbotConfigRepository extends JpaRepository<ChatbotConfig, String> {
    Optional<ChatbotConfig> findFirstByLocale(String locale);
}
