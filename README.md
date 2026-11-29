# Merghni — plateforme de services

Monorepo universitaire de mise en relation entre clients et fournisseurs. Ce dépôt couvre le périmètre Client; les fonctions fournisseur et administration restent hors périmètre, à l'exception des stubs partagés indispensables aux parcours Client.

## Fonctionnalités prévues

- Visiteur : consulter et rechercher les services publics (MS4/MS9).
- Client : inscription soumise à approbation, authentification (MS8), profil, recherche, demandes et notifications (MS11), avis après prestation terminée (MS10), chatbot à réponses prédéfinies (MS12).
- Interface française/arabe avec RTL, carte OpenStreetMap/Leaflet et saisie manuelle de zone en repli.
- Annulation libre lorsque la demande est `PENDING`, puis jusqu'à 24 h avant la prestation après acceptation.
- Paiement de la prestation hors plateforme.

## Structure

| Dossier | Contenu |
|---|---|
| `backend/` | API REST Spring Boot, Java 21, MySQL/Flyway |
| `frontend/` | Angular 20, TypeScript strict, traduction FR/AR |
| `mobile/` | Phase ultérieure — non créée dans cet environnement (Flutter SDK absent) |
| `docs/` | CDC, décisions, maquettes, diagrammes Mermaid et rapport |
| `.github/workflows/` | CI et déploiement du frontend |

Architecture et parcours sont décrits dans [`docs/diagrammes/`](docs/diagrammes/).

## Prérequis

- Docker Desktop avec Docker Compose (mode recommandé)
- Git
- Pour lancer hors conteneurs : Java 21, Maven, Node.js 22 et Angular CLI 20
- Flutter requis uniquement pour la phase mobile

## Démo locale

Depuis la racine du dépôt :

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Ouvrir `http://localhost:4200`; l'API et Swagger seront accessibles sur `http://localhost:8080` et `http://localhost:8080/swagger-ui.html`. Les valeurs par défaut sont réservées à la démonstration locale. Ne pas les réutiliser en production.

Comptes de démonstration (seed activé uniquement par Compose / profil de test) :

| Rôle | Identifiant | Mot de passe local |
|---|---|---|
| Administrateur minimal (approbation d'inscription) | `admin@example.test` | `local-demo-admin-password` |
| Client approuvé | `client@example.test` | `local-demo-client-password` |
| Fournisseur stub approuvé | `provider@example.test` | `local-demo-provider-password` |

Arrêt : `docker compose down`. Pour supprimer aussi les données MySQL locales, `docker compose down --volumes`.

## Configuration et sécurité

Copier `.env.example` vers `.env`, puis remplacer les valeurs de démonstration avant tout déploiement. Aucun fichier `.env` ne doit être commité. Les règles métier sont imposées par l'API, et non par le seul frontend.

## API

La documentation OpenAPI sera fournie par Springdoc à `/swagger-ui.html` lorsque l'API est lancée. Les routes et rôles seront documentés avec leur implémentation.

## Déploiement

- Frontend : GitHub Pages via `.github/workflows/pages.yml`. L'action configure le `base-href` du dépôt et publie le fallback SPA `404.html`.
- Backend + MySQL : Docker Compose est le mode démo/repli. Un hébergeur gratuit avec Docker et stockage persistant devra être choisi et configuré par la propriétaire; offres gratuites, disponibilité et persistance peuvent changer et ne sont pas garanties.
- CI : build et tests backend/frontend à chaque pull request et push sur `main`/`develop`.
- Le dépôt n'a pas encore de remote GitHub ni de secrets de déploiement configurés; aucune URL publique n'est donc annoncée. Docker n'est pas installé localement, le mode Compose n'a donc pas été exécuté ici.
- Pour publier : créer un dépôt GitHub et y configurer un remote; activer GitHub Pages avec GitHub Actions; ajouter `APP_JWT_SECRET`, les identifiants MySQL et les secrets du fournisseur d'hébergement dans GitHub Actions / le tableau de bord de l'hébergeur. Les valeurs d'exemple ne doivent jamais être réutilisées.

## Sources et décisions

- CDC : [`docs/cahier-des-charges.pdf`](docs/cahier-des-charges.pdf)
- Décisions validées : [`docs/decisions.md`](docs/decisions.md)
- Écarts et questions ouvertes : [`docs/ecarts-et-precisions.md`](docs/ecarts-et-precisions.md)
- Maquettes / diagrammes reçus : [`docs/tableau/`](docs/tableau/)

## Rapport et soutenance

Le rapport est fourni dans [`docs/rapport/rapport-final.md`](docs/rapport/rapport-final.md). Les captures de l'application finale ne sont pas incluses : l'API/MySQL et le mode Compose n'ont pas pu être démarrés sans Docker; les quatre maquettes sources sont conservées dans [`docs/tableau/`](docs/tableau/).
