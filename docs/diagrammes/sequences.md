# Séquences principales

## Authentification

```mermaid
sequenceDiagram
  actor Client
  participant UI as Angular
  participant API as Spring Security/API
  participant DB as MySQL
  Client->>UI: email ou téléphone + mot de passe
  UI->>API: POST /api/auth/login
  API->>DB: retrouver le compte
  DB-->>API: empreinte BCrypt + état du compte
  API->>API: vérifier mot de passe et statut
  API-->>UI: JWT + profil si autorisé
  UI-->>Client: ouvrir l'espace selon le rôle
```

## Recherche et réservation

```mermaid
sequenceDiagram
  actor Client
  participant UI as Angular
  participant API as API REST
  participant DB as MySQL
  Client->>UI: catégorie, zone, disponibilité, note
  UI->>API: GET /api/services avec filtres
  API->>DB: chercher services publics correspondants
  DB-->>API: services + évaluations
  API-->>UI: résultats et marqueurs de carte
  Client->>UI: sélectionner un service et un créneau
  UI->>API: POST /api/client/appointments (JWT)
  API->>API: vérifier rôle, validation et approbation
  API->>DB: créer PENDING + notification
  DB-->>API: réservation créée
  API-->>UI: confirmation
```

## Avis

```mermaid
sequenceDiagram
  actor Client
  participant UI as Angular
  participant API as API REST
  participant Mod as Service de modération
  participant DB as MySQL
  Client->>UI: note et commentaire
  UI->>API: POST /api/client/reviews (JWT)
  API->>API: vérifier client approuvé et réservation COMPLETED
  API->>Mod: vérifier termes configurés
  Mod-->>API: résultat de contrôle
  alt contenu autorisé
    API->>DB: enregistrer avis publiable
    API-->>UI: avis publié
  else contenu bloqué
    API->>DB: journaliser incident, avertissement et notification
    API-->>UI: avis bloqué + information de contestation
  end
```
