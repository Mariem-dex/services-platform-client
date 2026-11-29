# Rapport final — Services, périmètre Client

> État de livraison vérifié le 29 novembre 2026. Ce rapport distingue les fonctions implémentées des étapes encore bloquées par les prérequis locaux ou les décisions métier manquantes.

## 1. Introduction, contexte et problématique

Services est une plateforme de mise en relation entre des clients et des fournisseurs de services. Le besoin Client consiste à découvrir des prestations de proximité, vérifier les informations du fournisseur, envoyer une demande de réservation et suivre son état, tout en respectant l'approbation des comptes, la modération et la protection des données.

Cette livraison couvre le Web (Angular) et l'API (Spring Boot) de la partie Client. Les fonctions complètes Fournisseur, Administrateur et Admin SaaS restent à d'autres contributeurs. Les stubs partagés sont limités à l'approbation d'inscription, aux données de démonstration et à la réponse d'un fournisseur pour permettre les tests de bout en bout.

## 2. Acteurs

| Acteur | Responsabilités dans ce périmètre |
|---|---|
| Visiteur | Parcourir, filtrer et rechercher les services publics; voir les profils et les avis publiés; s'inscrire; utiliser le chatbot prédéfini. |
| Client approuvé | S'authentifier, gérer son profil et ses préférences, réserver, annuler selon les règles, suivre les demandes, consulter les notifications, publier un avis après une prestation terminée et contester un blocage de contenu. |
| Administrateur (stub minimal) | Approuver ou refuser les inscriptions client/fournisseur. L'administration complète des comptes, catégories et sanctions est hors périmètre. |
| Fournisseur (stub minimal) | Fournir des services et des plages de disponibilité de démonstration, et faire évoluer l'état d'une demande pour valider le flux Client. |

## 3. Besoins fonctionnels et non fonctionnels

### Besoins fonctionnels

- Consulter un catalogue public; filtrer par catégorie, zone, disponibilité datée et note; trier par pertinence, évaluation ou proximité.
- Consulter la fiche de service et les avis associés; utiliser la carte OpenStreetMap/Leaflet ou saisir manuellement une zone.
- S'inscrire comme Client ou Fournisseur avec approbation administrative obligatoire; se connecter par e-mail ou téléphone; réinitialiser et changer son mot de passe.
- Gérer les informations du profil, la langue (français/arabe), le thème et la préférence de rappel.
- Envoyer une demande `PENDING`, suivre les états `PENDING`, `ACCEPTED`, `REFUSED`, `CANCELLED`, `COMPLETED`, et recevoir une notification à chaque changement d'état.
- Annuler librement une demande `PENDING`; après acceptation, annuler au plus tard 24 heures avant l'heure prévue.
- Publier au plus un avis par prestation `COMPLETED`; bloquer le contenu contenant un terme configuré et permettre une contestation.
- Orienter le visiteur ou le client avec un chatbot à réponses prédéfinies; proposer un signalement de fournisseur traité par revue humaine.

### Besoins non fonctionnels

- API REST Spring Boot 3 / Java 21, Spring Security, JWT, BCrypt, RBAC et validation serveur.
- Persistance MySQL versionnée par Flyway; DTO aux frontières HTTP, couches controller/service/repository et OpenAPI.
- Frontend Angular 20, TypeScript strict, `ngx-translate`, rendu responsive et RTL pour l'arabe.
- Erreurs HTTP explicites, CORS configurable, requêtes paramétrées par JPA et secrets configurés par environnement.
- Tests backend JUnit 5/Mockito/MockMvc, tests frontend automatisés et CI GitHub Actions.

## 4. User stories du périmètre

| ID / priorité | User story |
|---|---|
| MS4 — faible | En tant que visiteur, je consulte les services publiés. |
| MS8 | En tant que client, je m'authentifie avec mon e-mail ou mon téléphone et mon mot de passe. |
| MS9 — haute | En tant que client ou visiteur, je consulte et recherche des services par catégorie, zone, disponibilité et note, puis je trie les résultats. |
| MS10 — haute | En tant que client, je publie une évaluation après une prestation terminée. |
| MS11 — haute | En tant que client, je suis l'état de mes demandes et les annule si les règles le permettent. |
| MS12 | En tant que client ou visiteur, je décris mon besoin au chatbot pour être orienté vers des services appropriés. |
| CDC 6.1 | En tant que visiteur, je crée un compte Client; l'utilisation des fonctions protégées attend l'approbation. |
| Maquettes / décisions | En tant que client, je gère mon profil, mes préférences, mes notifications, mes réservations, les avis et les contestations de modération. |

Les 20 routes d'écran attendues sont définies dans [`../conformite.md`](../conformite.md) : accueil, inscription, connexion, récupération du mot de passe, tableau de bord, recherche, résultats, carte, fiches fournisseur/service, création/liste/détail des réservations, liste/création d'avis, chatbot, notifications, signalement et profil/édition. Inscription et connexion partagent un composant configurable par route.

## 5. Cas d'utilisation

Les diagrammes Mermaid et PlantUML sont dans [`../diagrammes/use-cases.md`](../diagrammes/use-cases.md) et [`../diagrammes/cas-utilisation-client.puml`](../diagrammes/cas-utilisation-client.puml). Le flux principal est : le visiteur recherche puis consulte une fiche; le client approuvé demande une réservation; le stub fournisseur accepte/refuse puis termine la prestation; le client suit l'état, reçoit des notifications et peut publier un avis seulement après `COMPLETED`.

## 6. Modèle de classes et entités

Le diagramme détaillé est dans [`../diagrammes/class-model.md`](../diagrammes/class-model.md) et en PlantUML directement exploitable dans [`../diagrammes/classes-client.puml`](../diagrammes/classes-client.puml). Le modèle métier fourni (`User`, `Client`, `Provider`, `Service`, `Appointment`, `Review`, `Conversation`, `ChatBot`, `Notification`) est conservé. Dans l'implémentation, `ClientProfile` et `ProviderProfile` sont des profils associés à `UserAccount`, et non des sous-classes JPA.

Entités et justifications supplémentaires :

| Entité | Justification fonctionnelle/technique |
|---|---|
| `ServiceCategory` | Les catégories doivent être administrables et filtrables; le stub fournit une catégorie de démonstration, sans imposer de taxonomie métier. |
| `ProviderAvailability` | Représente les plages horaires nécessaires au filtre de disponibilité datée et à la validation serveur de l'heure demandée. Les plages seedées sont temporaires et en UTC. |
| `ModerationIncident` | Trace les contenus bloqués automatiquement et les signalements, conformément aux règles de modération et de revue humaine. |
| `ModerationAppeal` | Enregistre la contestation dans l'application. |
| `PasswordResetToken` | Stocke une empreinte de jeton temporaire à usage unique pour la récupération d'accès. |

Les autres entités métier prévues par le diagramme initial sont `UserAccount`, `ClientProfile`, `ProviderProfile`, `ServiceOffering`, `Appointment`, `Review`, `Notification`, `Conversation` et `ChatbotConfig`.

## 7. MCD et MLD

Le MCD et le MLD relationnel versionnés sont documentés dans [`../diagrammes/data-model.md`](../diagrammes/data-model.md). Les relations structurantes sont : un fournisseur propose des services; chaque service appartient à une catégorie; un client demande des rendez-vous; chaque rendez-vous concerne un service et un fournisseur; un rendez-vous terminé peut donner lieu à un avis unique; les notifications sont rattachées à un compte et éventuellement à un rendez-vous.

Les contraintes physiques et clés étrangères sont définies dans Flyway ([migration V1](../../backend/src/main/resources/db/migration/V1__create_client_domain.sql)). Les identifiants sont des chaînes UUID de 36 caractères.

## 8. Diagrammes de séquence requis

Les diagrammes Mermaid complets sont dans [`../diagrammes/sequences.md`](../diagrammes/sequences.md) :

1. **Connexion** : Angular envoie l'identifiant et le mot de passe; l'API vérifie BCrypt et l'état d'approbation puis retourne un JWT.
2. **Recherche + réservation** : le catalogue applique les filtres publics; à la réservation, l'API vérifie l'identité, l'approbation, l'état du service, le créneau futur et la disponibilité enregistrée avant de créer `PENDING` et les notifications.
3. **Avis** : l'API vérifie le propriétaire, l'état `COMPLETED`, l'unicité de l'avis et les termes interdits avant publication; le blocage est journalisé, notifié et contestable.

## 9. Architecture

Diagramme : [`../diagrammes/architecture.md`](../diagrammes/architecture.md). Le navigateur Angular communique avec l'API Spring Boot REST. L'API sépare contrôleurs, DTO, services métier, repositories et entités JPA; Flyway crée le schéma MySQL. Le stub `sharedstub` isole les modèles et endpoints d'approbation/réponse fournisseur. La communication mobile Flutter reste une cible future, pas un composant livré.

Principaux endpoints documentés par OpenAPI :

| Fonction | Endpoint |
|---|---|
| Inscription / connexion / déconnexion / utilisateur courant | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me` |
| Catalogue public / catégories / détail | `GET /api/services`, `GET /api/services/categories`, `GET /api/services/{serviceId}` |
| Profil / changement de mot de passe | `GET, PUT /api/client/profile`, `POST /api/client/profile/password` |
| Réservation / suivi / détail / annulation | `POST, GET /api/client/appointments`, `GET /api/client/appointments/{appointmentId}`, `PATCH /api/client/appointments/{appointmentId}/cancel` |
| Avis / avis du client et fournisseur / contestation | `POST, GET /api/client/reviews`, `GET /api/reviews/provider/{providerId}`, `POST /api/client/moderation/appeals` |
| Notifications | `GET /api/client/notifications`, `PATCH /api/client/notifications/{notificationId}/read` |
| Signalements et incidents du client | `POST /api/client/moderation/reports`, `GET /api/client/moderation/incidents` |
| Chatbot / récupération | `POST /api/chatbot/messages`, `POST /api/auth/password-reset/request`, `POST /api/auth/password-reset/confirm` |

## 10. Maquettes et captures

Les quatre fichiers de référence fournis sont conservés dans [`../tableau/`](../tableau/) :

- [Maquette initiale](../tableau/WhatsApp%20Image%202026-11-29%20at%2010.41.02.jpeg)
- [Maquette complémentaire 1](../tableau/WhatsApp%20Image%202026-11-29%20at%2010.41.02%20%281%29.jpeg)
- [Maquette complémentaire 2](../tableau/WhatsApp%20Image%202026-11-29%20at%2010.41.02%20%282%29.jpeg)
- [Maquette complémentaire 3](../tableau/WhatsApp%20Image%202026-11-29%20at%2010.41.02%20%283%29.jpeg)

Les captures d'écran finales de l'application ne sont pas incluses. Le frontend est compilé et ses tests passent, mais le backend/MySQL n'a pas été lancé comme démonstration intégrée et Docker n'est pas installé dans cet environnement; les captures ne doivent donc pas être présentées comme des parcours réellement exécutés.

## 11. Tests et validation

Résultats effectivement observés :

| Commande | Résultat |
|---|---|
| `C:\Users\Amal\.maven\maven-3.10.2\bin\mvn.cmd -f backend\pom.xml clean verify` | Réussi : 13 tests déclarés, 12 réussis, 0 échec, 0 erreur, 1 test MySQL conditionnel ignoré; les tests MockMvc utilisent H2/Flyway. |
| Depuis `frontend\`: `npm run test:ci` | Réussi : 8 tests frontend. |
| Depuis `frontend\`: `npm run build` | Réussi : bundle Angular de production produit dans `frontend/dist/services-client`. |
| PlantUML 1.2025.10 avec `-checkonly` sur les deux diagrammes | Réussi : les fichiers `.puml` sont syntaxiquement valides. |

Le test d'intégration couvre notamment l'approbation, le filtrage des services, la recommandation du chatbot par catégorie/zone/disponibilité, le rejet d'un créneau hors disponibilité, RG4/RG5/RG7/RG10/RG14, l'annulation, les notifications, le signalement, la déconnexion et l'invalidation du JWT après changement de mot de passe. La vérification MySQL réelle et `docker compose up --build` restent non exécutées faute de Docker/MySQL local. Le détail de conformité par section est dans [`../conformite.md`](../conformite.md), et la procédure MySQL dans [`../tests-mysql.md`](../tests-mysql.md).

## 12. Déploiement et exploitation

- **Démo locale préparée** : `Copy-Item .env.example .env`, puis `docker compose up --build`; l'application Web est prévue sur `http://localhost:4200`, l'API sur `http://localhost:8080` et Swagger sur `/swagger-ui.html`. Docker n'étant pas installé ici, ce parcours reste à exécuter sur une machine équipée.
- **Frontend** : workflow GitHub Pages présent dans `.github/workflows/pages.yml`; le dépôt distant n'est pas configuré, donc aucune URL publiée n'existe.
- **Backend + MySQL** : Dockerfile backend et Compose livrés. Aucun hébergeur n'a été activé; la démo Compose est le mode de repli. Les offres gratuites et leur persistance peuvent changer.
- **CI** : workflow `.github/workflows/ci.yml` configure build et tests backend/frontend sur push et pull request.
- **Actions manuelles** : créer le dépôt GitHub et configurer le remote; activer Pages par GitHub Actions; créer le service d'hébergement backend/MySQL; définir `APP_JWT_SECRET`, secrets de base de données, CORS et URL frontend dans les secrets d'environnement. Ne jamais utiliser les mots de passe locaux de démonstration en production.
- **Mobile** : aucune application Flutter n'a été créée ou validée; le SDK Flutter est absent. C'est une phase restante.

## 13. Difficultés et limites restantes

- Les termes interdits sont configurables et vides par défaut en production; la valeur de test `badword,café` ne sert qu'aux tests. Aucune durée de suspension ni seuil de sanction n'est inventé. Les récidives sont bloquées et transmises à une revue humaine, sans suspension automatique.
- La liste définitive des catégories, les disponibilités réelles et le fuseau horaire de production ne sont pas fournis. Le seed de démo utilise Plomberie et des plages UTC sur les 14 prochains jours.
- Le délai et le canal du rappel de rendez-vous ne sont pas définis; seule la préférence du client est persistée, aucun rappel planifié n'est envoyé.
- Le signalement est enregistré pour revue humaine, mais l'interface et le traitement administratif de la modération complète appartiennent à l'autre périmètre.
- Docker, Flutter, remote GitHub, compte hébergeur et secrets de publication manquent; Compose, mobile et déploiement public ne sont pas vérifiés.
- La revue de sécurité de base ne remplace pas un audit indépendant. Aucun rate limiting / verrouillage de connexion n'est configuré; SMTP doit être configuré pour la récupération par e-mail; une validation de sécurité avant exposition publique reste nécessaire.
- Aucun commit ni historique distant n'est fourni dans cette livraison; le dépôt local est sur `develop`, sans remote GitHub configuré.

## 14. Conclusion

Le noyau Client Web/API est implémenté et les validations ciblées backend/frontend réussissent. Les règles essentielles sont exécutées côté serveur, dont l'approbation, les transitions de réservation, la disponibilité, les avis après prestation terminée, les notifications et la modération sans sanction automatique non approuvée. La livraison n'est toutefois pas présentée comme déployée ni complète côté mobile : ces étapes requièrent les outils et accès listés ci-dessus.

## 15. Points à présenter à la soutenance

1. Le périmètre Client et la séparation claire avec les stubs Fournisseur/Administrateur.
2. Les règles métier imposées côté serveur et les états de réservation.
3. Le flux complet recherche → disponibilité → demande `PENDING` → notification → suivi/annulation.
4. Les contrôles d'accès JWT, BCrypt, approbation et invalidation des anciens jetons.
5. La règle d'avis uniquement après `COMPLETED`, le filtre de contenu configurable et la contestation.
6. La gestion français/arabe, le RTL, la préférence de profil et l'utilisation explicite de la géolocalisation.
7. Les diagrammes Mermaid, les relations MCD/MLD et la justification des entités additionnelles.
8. Les résultats de tests et la différence entre build validé et déploiement encore bloqué par Docker/accès.
9. Les décisions restant à confirmer : politique de modération, taxonomie, fuseau horaire, délai/canal du rappel.
