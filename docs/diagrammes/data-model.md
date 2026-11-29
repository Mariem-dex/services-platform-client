# Modèles conceptuel et logique

## MCD

```mermaid
erDiagram
  USER ||--o| CLIENT_PROFILE : owns
  USER ||--o| PROVIDER_PROFILE : owns
  PROVIDER_PROFILE ||--o{ SERVICE : proposes
  SERVICE_CATEGORY ||--o{ SERVICE : classifies
  PROVIDER_PROFILE ||--o{ AVAILABILITY : defines
  CLIENT_PROFILE ||--o{ APPOINTMENT : requests
  PROVIDER_PROFILE ||--o{ APPOINTMENT : receives
  SERVICE ||--o{ APPOINTMENT : concerns
  APPOINTMENT ||--o| REVIEW : permits
  CLIENT_PROFILE ||--o{ REVIEW : writes
  PROVIDER_PROFILE ||--o{ REVIEW : receives
  USER ||--o{ NOTIFICATION : receives
  CLIENT_PROFILE ||--o{ CONVERSATION : starts
  CONVERSATION }o--|| CHAT_BOT : handled_by
  USER ||--o{ MODERATION_INCIDENT : concerns
  MODERATION_INCIDENT ||--o{ MODERATION_APPEAL : may_receive
  USER ||--o{ PASSWORD_RESET_TOKEN : owns
```

## MLD (relationnel logique)

```text
USER_ACCOUNT(id PK, name, email NULL UNIQUE, phone NULL UNIQUE, password_hash, role,
             account_status, token_version, created_at)
CLIENT_PROFILE(id PK, user_id FK UNIQUE -> USER_ACCOUNT.id, address, preferred_language,
               theme, appointment_reminders)
PROVIDER_PROFILE(id PK, user_id FK UNIQUE -> USER_ACCOUNT.id, domain, zone, latitude, longitude)
SERVICE_CATEGORY(id PK, name UNIQUE, active)
SERVICE_OFFERING(id PK, provider_id FK -> PROVIDER_PROFILE.id,
                 category_id FK -> SERVICE_CATEGORY.id, title, description,
                 zone, price, available)
PROVIDER_AVAILABILITY(id PK, provider_id FK -> PROVIDER_PROFILE.id, starts_at, ends_at)
APPOINTMENT(id PK, client_id FK -> CLIENT_PROFILE.id,
            provider_id FK -> PROVIDER_PROFILE.id, service_id FK -> SERVICE_OFFERING.id,
            scheduled_at, status, created_at, updated_at)
REVIEW(id PK, appointment_id UNIQUE/FK -> APPOINTMENT.id,
       client_id FK -> CLIENT_PROFILE.id, provider_id FK -> PROVIDER_PROFILE.id,
       rating, comment, created_at)
NOTIFICATION(id PK, user_id FK -> USER_ACCOUNT.id, appointment_id NULL/FK -> APPOINTMENT.id,
             type, message, read_at NULL, created_at)
MODERATION_INCIDENT(id PK, user_id FK -> USER_ACCOUNT.id, source, content_type,
                    target_type NULL, target_id NULL, matched_term NULL, details NULL,
                    status, decision_reason NULL, decided_by_user_id NULL, created_at)
MODERATION_APPEAL(id PK, incident_id FK -> MODERATION_INCIDENT.id,
                  user_id FK -> USER_ACCOUNT.id, reason, status, created_at)
PASSWORD_RESET_TOKEN(id PK, user_id FK -> USER_ACCOUNT.id, token_hash UNIQUE,
                     expires_at, used_at NULL, created_at)
CONVERSATION(id PK, client_id NULL/FK -> CLIENT_PROFILE.id, chatbot_id FK -> CHAT_BOT.id, created_at)
CHAT_BOT(id PK, name, locale)
```

Les profils sont des entités liées à `USER_ACCOUNT` plutôt qu'une hiérarchie JPA. `SERVICE_CATEGORY` et `PROVIDER_AVAILABILITY` sont requis pour gérer les catégories et filtrer les plages datées; leurs seuls contenus fournis sont des données de démonstration. Les tables de modération et de réinitialisation soutiennent les règles CDC de traçabilité, contestation et récupération du compte.
