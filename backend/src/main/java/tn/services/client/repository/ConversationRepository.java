package tn.services.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.domain.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, String> {
}
