package tn.services.client.sharedstub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "client_profile")
@Getter
@Setter
@NoArgsConstructor
public class ClientProfile {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private UserAccount user;

    @Column(length = 255)
    private String address;

    @Column(name = "preferred_language", nullable = false, length = 8)
    private String preferredLanguage = "fr";

    @Column(nullable = false, length = 16)
    private String theme = "system";

    @Column(name = "appointment_reminders", nullable = false)
    private boolean appointmentReminders = true;
}
