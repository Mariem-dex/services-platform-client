# Architecture cible

```mermaid
flowchart TB
  Browser[Browser / Angular 20]
  Mobile[Flutter client]
  Api[Spring Boot REST API]
  Security[Spring Security / JWT / RBAC]
  Domain[Services métier]
  Persistence[Repositories / DTO mappers]
  DB[(MySQL)]
  Migration[Flyway]
  Map[OpenStreetMap / Leaflet]
  Browser --> Api
  Mobile --> Api
  Browser --> Map
  Api --> Security
  Security --> Domain
  Domain --> Persistence
  Persistence --> DB
  Migration --> DB
```

L'API est en couches (`controller -> service -> repository`) avec DTO et mapper aux frontières. `shared-stub` contient uniquement les interactions fournisseur/admin nécessaires à la partie Client. Les clients Web et Flutter partagent l'API; les règles métier restent côté serveur.
