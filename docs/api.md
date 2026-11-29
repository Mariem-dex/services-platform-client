# API REST — partie Client

Base locale : `http://localhost:8080`. Tous les corps et réponses sont en JSON UTF-8 sauf les réponses explicitement indiquées sans contenu. Les points d'accès protégés utilisent `Authorization: Bearer <JWT>`. L'API Swagger est disponible sur `/swagger-ui.html`.

## Codes d'erreur communs

Les erreurs JSON ont la forme :

```json
{
  "timestamp": "2026-11-29T10:00:00Z",
  "status": 400,
  "code": "VALIDATION_FAILED",
  "message": "One or more fields are invalid.",
  "fieldErrors": { "field": "validation message" }
}
```

Les erreurs de validation retournent `400 VALIDATION_FAILED`; les erreurs métier utilisent les codes indiqués ci-dessous; les conflits d'intégrité peuvent retourner `409 RESOURCE_CONFLICT`. Une requête protégée sans jeton valide retourne `401`; un rôle non autorisé retourne `403`.

## Authentification et compte

### `POST /api/auth/register`

- **Description :** crée une inscription Client ou Fournisseur en attente de décision.
- **Autorisation :** publique.
- **Body :**

```json
{
  "name": "Client Demo",
  "email": "client@example.org",
  "phone": null,
  "password": "ClientPass123!",
  "accountType": "CLIENT",
  "address": "Tunis",
  "domain": null,
  "zone": null
}
```

Un e-mail ou téléphone est obligatoire. Pour `PROVIDER`, `domain` et `zone` sont requis. Le mot de passe fait 8 à 72 caractères.
- **201 :** `{"userId":"uuid","role":"CLIENT","status":"PENDING_APPROVAL","message":"Registration submitted; administrator approval is required before protected actions."}`
- **400 :** validation invalide ou moyen de contact absent (`CONTACT_REQUIRED`, `PROVIDER_DETAILS_REQUIRED`).
- **409 :** e-mail ou téléphone déjà utilisé (`ACCOUNT_EXISTS`).

### `POST /api/auth/login`

- **Description :** authentifie avec e-mail ou téléphone.
- **Autorisation :** publique.
- **Body :** `{"identifier":"client@example.org","password":"ClientPass123!"}`
- **200 :** `{"accessToken":"<JWT>","tokenType":"Bearer","expiresAt":"2026-11-29T11:00:00Z","userId":"uuid","name":"Client Demo","role":"CLIENT"}`
- **400 :** champs manquants.
- **401 :** identifiant ou mot de passe invalide (`INVALID_CREDENTIALS`).
- **403 :** inscription en attente, refusée ou compte suspendu (`ACCOUNT_PENDING_APPROVAL`, `ACCOUNT_REJECTED`, `ACCOUNT_SUSPENDED`).

### `POST /api/auth/logout`

- **Description :** incrémente la version de jeton du compte et révoque le JWT courant.
- **Autorisation :** tout compte authentifié.
- **Body :** aucun (un objet JSON vide est accepté).
- **204 :** aucun corps.
- **401 :** jeton absent, expiré ou déjà révoqué.

### `GET /api/auth/me`

- **Description :** retourne le compte associé au jeton courant.
- **Autorisation :** tout compte authentifié.
- **Paramètres/body :** aucun.
- **200 :** `{"id":"uuid","name":"Client Demo","email":"client@example.org","phone":null,"role":"CLIENT","status":"APPROVED"}`
- **401 :** jeton invalide.
- **404 :** compte absent (`ACCOUNT_NOT_FOUND`).

### `POST /api/auth/password-reset/request`

- **Description :** demande un lien de réinitialisation temporaire envoyé par courriel.
- **Autorisation :** publique.
- **Body :** `{"email":"client@example.org"}`
- **202 :** aucun corps. Pour envoyer le courriel, SMTP doit être configuré.
- **400 :** courriel absent/invalide.

### `POST /api/auth/password-reset/confirm`

- **Description :** consomme un jeton de réinitialisation valide et définit un nouveau mot de passe.
- **Autorisation :** publique, avec jeton à usage unique dans le body.
- **Body :** `{"token":"<reset-token>","newPassword":"NewPass123!"}`
- **204 :** aucun corps.
- **400 :** données invalides ou jeton absent/expiré/déjà utilisé.

## Catalogue public et fournisseurs

### `GET /api/services`

- **Description :** liste les services de fournisseurs approuvés, filtrés et triés.
- **Autorisation :** publique.
- **Paramètres query facultatifs :** `category`, `zone`, `available` (`true|false`), `minRating` (`0..5`), `sort` (`relevance|rating|proximity`), `latitude` (`-90..90`), `longitude` (`-180..180`), `availableOn` (`YYYY-MM-DD`), `providerId`.
- **200 :** tableau `ServiceCardResponse`, par exemple :

```json
[{
  "id":"service-uuid",
  "title":"Réparation de fuite",
  "description":"Intervention à domicile",
  "category":"Plomberie",
  "zone":"Tunis",
  "price":45.00,
  "available":true,
  "providerId":"provider-uuid",
  "providerName":"Prestataire Demo",
  "providerDomain":"Plomberie",
  "latitude":36.8065,
  "longitude":10.1815,
  "averageRating":4.5
}]
```

- **400 :** note hors intervalle, tri invalide ou coordonnées incomplètes/hors plage (`INVALID_RATING_FILTER`, `INVALID_SORT`, `INVALID_COORDINATES`).

### `GET /api/services/categories`

- **Description :** renvoie les noms des catégories actives.
- **Autorisation :** publique.
- **200 :** `["Plomberie","Électricité"]`.

### `GET /api/services/{serviceId}`

- **Description :** retourne le détail public d'un service et un résumé fournisseur.
- **Autorisation :** publique.
- **Paramètre de chemin :** `serviceId` — UUID/identifiant de service.
- **200 :** objet `ServiceCardResponse` comme ci-dessus.
- **404 :** service absent ou fournisseur non approuvé (`SERVICE_NOT_FOUND`).

### `GET /api/providers/{providerId}`

- **Description :** résumé public d'un fournisseur approuvé, sans coordonnées privées de compte.
- **Autorisation :** publique.
- **Paramètre de chemin :** `providerId`.
- **200 :** `{"id":"provider-uuid","name":"Prestataire Demo","domain":"Plomberie","zone":"Tunis","latitude":36.8065,"longitude":10.1815}`
- **404 :** fournisseur absent/non approuvé (`PROVIDER_NOT_FOUND`).

### `GET /api/reviews/provider/{providerId}`

- **Description :** avis publiés du fournisseur.
- **Autorisation :** publique.
- **Paramètre de chemin :** `providerId`.
- **200 :** tableau `ReviewResponse` (`id`, `appointmentId`, `clientId`, `providerId`, `rating`, `comment`, `createdAt`).

## Profil Client

Tous les endpoints de cette section exigent le rôle `CLIENT` et un compte approuvé.

### `GET /api/client/profile`

- **Description :** lit le profil et les préférences du Client courant.
- **Autorisation :** `CLIENT`.
- **200 :** `{"id":"profile-uuid","name":"Client Demo","email":"client@example.org","phone":null,"address":"Tunis","preferredLanguage":"fr","theme":"system","appointmentReminders":true,"accountStatus":"APPROVED"}`

### `PUT /api/client/profile`

- **Description :** met à jour le nom (si fourni), les coordonnées, l'adresse, la langue, le thème et le rappel.
- **Autorisation :** `CLIENT`.
- **Body :**

```json
{
  "name":"Client Demo",
  "email":"client@example.org",
  "phone":null,
  "address":"Tunis",
  "preferredLanguage":"fr",
  "theme":"system",
  "appointmentReminders":true
}
```

- **200 :** `ClientProfileResponse`.
- **400 :** données invalides ou absence de tout moyen de contact (`CONTACT_REQUIRED`).
- **409 :** e-mail/téléphone déjà utilisé (`EMAIL_IN_USE`, `PHONE_IN_USE`).

### `POST /api/client/profile/password`

- **Description :** vérifie l'ancien mot de passe, le remplace et révoque les jetons existants.
- **Autorisation :** `CLIENT`.
- **Body :** `{"currentPassword":"ClientPass123!","newPassword":"UpdatedPass123!"}`
- **204 :** aucun corps.
- **400 :** validation invalide ou ancien mot de passe incorrect (`CURRENT_PASSWORD_INVALID`).

## Réservations Client

Tous les endpoints ci-dessous exigent un compte `CLIENT` approuvé et non suspendu.

### `POST /api/client/appointments`

- **Description :** demande une réservation sur un service disponible et un créneau accepté.
- **Body :** `{"serviceId":"service-uuid","scheduledAt":"2026-12-01T10:00:00Z"}`
- **201 :** `AppointmentResponse` avec `status:"PENDING"`.
- **400 :** service ou horaire invalide/non futur.
- **401/403 :** authentification, rôle ou approbation manquante.
- **404 :** service absent/non approuvé (`SERVICE_NOT_FOUND`).
- **409 :** service ou fournisseur indisponible (`SERVICE_UNAVAILABLE`, `PROVIDER_UNAVAILABLE`).

### `GET /api/client/appointments`

- **Description :** liste les demandes du Client courant, triées par date décroissante.
- **200 :** tableau de `AppointmentResponse`.

### `GET /api/client/appointments/{appointmentId}`

- **Description :** détail d'une demande appartenant au Client courant.
- **200 :** `{"id":"appointment-uuid","serviceId":"service-uuid","serviceTitle":"Réparation de fuite","providerId":"provider-uuid","providerName":"Prestataire Demo","scheduledAt":"2026-12-01T10:00:00Z","status":"PENDING","canCancel":true,"reviewSubmitted":false}`
- **404 :** demande inexistante ou n'appartenant pas au Client (`APPOINTMENT_NOT_FOUND`).

### `PATCH /api/client/appointments/{appointmentId}/cancel`

- **Description :** annule une demande `PENDING` ou une demande `ACCEPTED` dont le début est dans au moins 24 heures.
- **Body :** aucun.
- **200 :** `AppointmentResponse` dont le statut est `CANCELLED`; une notification est créée.
- **404 :** demande inexistante/non détenue par le Client.
- **409 :** fenêtre de 24 h fermée (`CANCELLATION_WINDOW_CLOSED`) ou état non annulable (`APPOINTMENT_NOT_CANCELLABLE`).

`AppointmentResponse` contient les champs `id`, `serviceId`, `serviceTitle`, `providerId`, `providerName`, `scheduledAt`, `status`, `canCancel` et `reviewSubmitted`.

## Avis et modération

### `POST /api/client/reviews`

- **Description :** publie un avis unique pour une réservation terminée appartenant au Client courant.
- **Autorisation :** `CLIENT` approuvé et non suspendu.
- **Body :** `{"appointmentId":"appointment-uuid","rating":5,"comment":"Service efficace."}`; `rating` de 1 à 5, commentaire non vide de 2 000 caractères maximum.
- **201 :** `{"published":true,"review":{"id":"review-uuid","appointmentId":"appointment-uuid","clientId":"client-uuid","providerId":"provider-uuid","rating":5,"comment":"Service efficace.","createdAt":"2026-11-29T10:00:00Z"},"moderationIncidentId":null,"message":"Review published."}`
- **200 :** contenu bloqué par terme configuré (`published:false`, incident associé si le compte est connecté).
- **400 :** validation de body échouée.
- **404 :** réservation absente/non détenue (`APPOINTMENT_NOT_FOUND`).
- **409 :** prestation non terminée (`SERVICE_NOT_COMPLETED`) ou avis déjà soumis (`REVIEW_ALREADY_EXISTS`).

### `GET /api/client/reviews`

- **Description :** liste les avis publiés écrits par le Client courant.
- **Autorisation :** `CLIENT`.
- **200 :** tableau de `ReviewResponse`.

### `POST /api/client/moderation/reports`

- **Description :** enregistre un signalement pour revue humaine.
- **Autorisation :** `CLIENT`.
- **Body :** `{"targetType":"PROVIDER","targetId":"provider-uuid","details":"Motif du signalement."}`. `targetType` accepte `PROVIDER`, `REVIEW`, `USER` ou `APPOINTMENT`.
- **201 :** `{"id":"incident-uuid","status":"PENDING_REVIEW","message":"The report was recorded for administrator review."}`
- **400 :** validation invalide.

### `GET /api/client/moderation/incidents`

- **Description :** liste les incidents associés au Client courant (avertissements/incidents et signalements).
- **Autorisation :** `CLIENT`.
- **200 :** tableau contenant `id`, `source`, `contentType`, `targetType`, `targetId`, `status`, `decisionReason`, `createdAt`.

### `POST /api/client/moderation/appeals`

- **Description :** conteste un incident automatique appartenant au Client.
- **Autorisation :** `CLIENT`.
- **Body :** `{"incidentId":"incident-uuid","reason":"Je conteste ce blocage."}`
- **201 :** `{"id":"appeal-uuid","incidentId":"incident-uuid","status":"PENDING_REVIEW","createdAt":"2026-11-29T10:00:00Z"}`
- **400 :** validation invalide.
- **404 :** incident absent/non détenu (`MODERATION_INCIDENT_NOT_FOUND`).
- **409 :** incident non contestable ou appel déjà créé (`INCIDENT_NOT_CONTESTABLE`, `APPEAL_ALREADY_EXISTS`).

## Notifications

### `GET /api/client/notifications`

- **Description :** liste les notifications du Client courant; l'interface les regroupe par période.
- **Autorisation :** `CLIENT`.
- **200 :** tableau de `NotificationResponse` (`id`, `appointmentId`, `type`, `message`, `read`, `createdAt`).

### `PATCH /api/client/notifications/{notificationId}/read`

- **Description :** marque comme lue une notification appartenant au Client courant.
- **Autorisation :** `CLIENT`.
- **Body :** aucun.
- **200 :** `NotificationResponse` mise à jour.
- **404 :** notification absente/non détenue par le Client.

## Chatbot prédéfini

### `POST /api/chatbot/messages`

- **Description :** détecte une catégorie connue, répond en français/arabe et suggère jusqu'à trois services disponibles. Le contenu est contrôlé par les termes configurés.
- **Autorisation :** publique; un utilisateur authentifié peut être associé à la conversation.
- **Body :** `{"message":"Je cherche un plombier à Tunis","locale":"fr"}` (`message` jusqu'à 1 000 caractères; `locale` `fr|ar`).
- **200 :** `{"reply":"...","suggestedCategory":"Plomberie","services":[],"blocked":false,"moderationIncidentId":null}`
- **400 :** contenu ou langue invalide.

## Endpoints `shared-stub` hors interface Client

Ces opérations sont référencées pour expliciter le flux de bout en bout; elles ne constituent pas des fonctionnalités UI du Client.

### `PATCH /api/shared-stub/registrations/{userId}/decision`

- **Autorisation :** `ADMIN`.
- **Body :** `{"approved":false,"reason":"Motif facultatif."}`.
- **200 :** `RegistrationResponse` (`userId`, `role`, `status`, `message`); une notification est créée en cas d'approbation ou de refus.
- **400/404/409 :** données invalides, inscription absente ou déjà décidée.

### `PATCH /api/shared-stub/provider/appointments/{appointmentId}/status`

- **Autorisation :** `PROVIDER`.
- **Body :** `{"status":"ACCEPTED"}`; transitions permises : `PENDING` vers `ACCEPTED|REFUSED`, puis `ACCEPTED` vers `COMPLETED`.
- **200 :** `AppointmentResponse`; les changements d'état créent des notifications.
- **400/404/409 :** état invalide, demande absente/non détenue ou transition interdite.

## Recherche OpenAPI

La documentation machine-readable est servie par Springdoc sur `GET /v3/api-docs`; l'interface est `GET /swagger-ui.html`. Ces routes sont publiques.
