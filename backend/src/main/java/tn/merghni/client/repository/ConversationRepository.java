package tn.merghni.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.domain.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, String> {
}
