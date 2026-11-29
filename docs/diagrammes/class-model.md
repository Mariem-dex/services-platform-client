# Diagramme de classes — modèle partagé et Client

```mermaid
classDiagram
  class User {
    +UUID id
    +String name
    +String email
    +String phone
    +AccountStatus status
    +Role role
  }
  class ClientProfile {
    +String address
    +String preferredLanguage
    +String theme
  }
  class ProviderProfile {
    +String domain
    +String zone
  }
  class ServiceCategory {
    +String name
    +boolean active
  }
  class ServiceOffering {
    +UUID id
    +String title
    +String description
  }
  class ProviderAvailability {
    +Instant startsAt
    +Instant endsAt
  }
  class Appointment {
    +UUID id
    +Instant scheduledAt
    +AppointmentStatus status
  }
  class Review {
    +UUID id
    +int rating
    +String comment
  }
  class Notification {
    +UUID id
    +String message
    +Instant createdAt
    +boolean read
  }
  class ModerationIncident {
    +String source
    +String status
    +String targetType
  }
  class ModerationAppeal {
    +String reason
    +String status
  }
  class PasswordResetToken {
    +Instant expiresAt
    +Instant usedAt
  }
  class Conversation
  class ChatBot
  User "1" --> "0..1" ClientProfile : owns
  User "1" --> "0..1" ProviderProfile : owns
  ProviderProfile "1" --> "*" ServiceOffering : proposes
  ServiceCategory "1" --> "*" ServiceOffering : classifies
  ProviderProfile "1" --> "*" ProviderAvailability : defines
  ClientProfile "1" --> "*" Appointment : requests
  ServiceOffering "1" --> "*" Appointment : booked for
  ProviderProfile "1" --> "*" Appointment : receives
  Appointment "0..1" --> "0..1" Review : eligible after COMPLETED
  ClientProfile "1" --> "*" Review : writes
  ProviderProfile "1" --> "*" Review : receives
  User "1" --> "*" Notification : receives
  User "1" --> "*" ModerationIncident : concerns
  ModerationIncident "1" --> "*" ModerationAppeal : receives
  User "1" --> "*" PasswordResetToken : owns
  ClientProfile --> Conversation
  Conversation --> ChatBot
```

Le schéma du professeur est conservé comme modèle métier, tandis que les profils sont des entités liées à `User` dans le schéma JPA. `ServiceCategory`, `ProviderAvailability`, `ModerationIncident`, `ModerationAppeal` et `PasswordResetToken` sont justifiés dans le rapport par les règles de catégories/disponibilité, de modération/contestation et de récupération d'accès.
