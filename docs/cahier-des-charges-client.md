# Cahier des charges détaillé — Partie Client

## 1. Présentation générale

Services est une plateforme Web et mobile de mise en relation entre des clients et des fournisseurs de services. Le présent document formalise exclusivement le périmètre Client Web/API à partir du cahier des charges général et des précisions validées. Le cahier des charges général demeure prioritaire en cas de divergence.

## 2. Contexte et problématique

La recherche d'un professionnel de proximité peut demander de consulter plusieurs offres, de comparer leur zone, leur disponibilité et les évaluations, puis de prendre contact sans visibilité sur le suivi. Services centralise la consultation des services, la demande de réservation et les notifications d'état. La plateforme doit également protéger les comptes, restreindre les avis aux prestations achevées et modérer les contenus sans appliquer de sanctions automatiques non approuvées.

## 3. Objectif principal

Fournir au visiteur et au client une expérience cohérente permettant de découvrir les services disponibles et, pour un client approuvé, de gérer son compte, ses demandes, ses notifications et ses avis.

## 4. Objectifs spécifiques

- Rendre le catalogue et les informations publiques consultables sans authentification.
- Permettre l'inscription et l'authentification sécurisée.
- Proposer une recherche par catégorie, zone, disponibilité et note, avec tri et carte.
- Gérer les réservations, leur suivi, leurs transitions autorisées et leur annulation.
- Informer le client des changements d'état et des événements pertinents.
- Autoriser un avis uniquement après une prestation `COMPLETED`.
- Fournir un chatbot prédéfini remplaçable par une autre implémentation.
- Enregistrer les incidents de modération et permettre leur contestation dans l'application.

## 5. Périmètre fonctionnel de la partie Client

### Inclus

- MS4 : consultation publique des services.
- MS8 : authentification Client.
- MS9 : consultation, recherche, filtres, tri et localisation des services.
- MS10 : rédaction d'un feedback après la prestation.
- MS11 : suivi et annulation des demandes de réservation.
- MS12 : orientation par un chatbot à réponses prédéfinies.
- Inscription, réinitialisation de mot de passe, profil et préférences.
- Notifications, signalement Client et contestation d'un blocage automatique.

### Exclus

- Les interfaces et opérations complètes du Fournisseur, de l'Administrateur et de l'Administrateur SaaS.
- Le paiement du service sur la plateforme.
- La gestion des sanctions et des catégories par une interface d'administration.
- La version mobile Flutter, prévue après la réalisation Web.

Les contrôleurs `shared-stub` se limitent aux opérations indispensables aux parcours Client : décision d'inscription et réponse du fournisseur à une réservation. Ils ne constituent pas les espaces complets de ces rôles.

## 6. Identification des acteurs concernés

| Acteur | Interaction avec le périmètre |
|---|---|
| Visiteur | Consulte le catalogue, recherche, ouvre la carte et les fiches publiques, s'inscrit, utilise le chatbot et demande une réinitialisation de mot de passe. |
| Client en attente | Peut consulter les pages publiques; l'authentification et les fonctions protégées restent refusées tant que l'inscription n'est pas approuvée. |
| Client approuvé | Gère son profil, crée/suit/annule ses réservations, reçoit des notifications, publie un avis après prestation terminée, signale un élément et conteste un blocage. |
| Fournisseur (stub) | Met à disposition les données de démonstration et accepte, refuse ou termine une demande pour permettre la vérification du flux Client. |
| Administrateur (stub) | Approuve ou refuse une inscription; le refus crée une notification. Les autres fonctions d'administration sont hors périmètre. |
| Administrateur SaaS | Aucun écran ni traitement dans la partie Client. |

## 7. Description détaillée des besoins fonctionnels

### 7.1 Découverte et recherche

Le visiteur ou le client consulte les services publiés et peut appliquer les filtres disponibles : catégorie, zone, disponibilité générale ou datée et note minimale. Les résultats peuvent être triés par pertinence, évaluation ou proximité. La géolocalisation est déclenchée par une action explicite; en cas d'indisponibilité ou de refus, la zone peut être saisie manuellement.

### 7.2 Fiches de service et de fournisseur

Une fiche de service présente son titre, sa description, sa catégorie, son prix, sa disponibilité et sa zone, ainsi que le résumé public du fournisseur et les avis publiés. Le détail fournisseur agrège les services et avis accessibles publiquement. Aucune donnée privée de contact du fournisseur n'est renvoyée par le résumé public.

### 7.3 Inscription, authentification et compte

Le visiteur peut créer un compte Client avec nom, mot de passe et au moins un moyen de contact (courriel ou téléphone). L'inscription est `PENDING_APPROVAL`. L'administrateur doit l'approuver avant les actions protégées. Le refus produit une notification. La connexion accepte un courriel ou un téléphone et un mot de passe. Le client peut se déconnecter, changer son mot de passe et demander sa réinitialisation par courriel lorsque le SMTP est configuré.

### 7.4 Profil et préférences

Le client consulte et modifie son nom, ses moyens de contact, son adresse, sa langue, son thème et sa préférence de rappel de rendez-vous. Les langues de l'interface sont le français et l'arabe; la direction RTL est appliquée pour l'arabe. La préférence de rappel est conservée, mais aucun délai ou canal de rappel planifié n'est fixé.

### 7.5 Réservations et notifications

Le client approuvé sélectionne un service disponible, indique un instant futur et soumet une demande `PENDING`. Le serveur valide l'identité, le statut du compte, le service, la disponibilité du fournisseur et les règles de réservation. Le client consulte la liste et le détail de ses demandes. Chaque changement d'état produit une notification destinée au client. Les transitions du fournisseur sont limitées au stub requis pour tester le parcours.

### 7.6 Feedback et modération

Le client peut publier au plus un avis pour une réservation qui lui appartient et dont l'état est `COMPLETED`. La note est comprise entre 1 et 5. Les commentaires sont comparés aux termes configurés; une correspondance bloque la publication et crée un incident contestable. Les termes, niveaux de gravité, seuils et durées de suspension restent des paramètres à faire valider.

### 7.7 Chatbot et signalement

Le chatbot accepte une question en français ou en arabe, recherche une catégorie connue par ses règles prédéfinies, détecte une zone déjà utilisée par les services du catalogue, puis propose jusqu'à trois services actifs correspondants, triés par note. Son contrat est séparé de son implémentation pour permettre un remplacement ultérieur. Un client peut signaler un fournisseur depuis sa fiche; le signalement est enregistré pour revue humaine. Le traitement administratif du signalement ne fait pas partie du présent périmètre.

## 8. Besoins non fonctionnels

- Interface responsive pour ordinateur, tablette et mobile, avec navigation accessible au clavier et libellés de formulaire.
- Traduction initiale français/arabe et prise en charge RTL.
- API REST Spring Boot 3 / Java 21 et persistance MySQL versionnée par Flyway.
- Authentification JWT, mots de passe BCrypt, rôles séparés et contrôles côté serveur.
- DTO aux frontières HTTP; aucune entité JPA n'est exposée par un contrôleur.
- Validation serveur, paramètres de recherche vérifiés, erreurs explicites, CORS configurable et accès aux données via JPA paramétré.
- Tests backend JUnit 5/Mockito/MockMvc, tests Angular et CI build/test.
- Aucun secret commité; configuration par variables d'environnement.

## 9. Règles de gestion

| Référence | Règle |
|---|---|
| RG1–RG2 | Les règles générales gardent leur formulation d'origine dans le CDC; aucune définition supplémentaire n'est créée dans ce document. |
| RG4 | Seul un client authentifié et approuvé peut réserver ou noter; le serveur vérifie également le rôle et l'état actif du compte. |
| RG5 | Un avis n'est possible qu'après le passage de la prestation à `COMPLETED`. Un seul avis est permis par réservation. |
| RG6 | Le refus d'inscription crée une notification au compte concerné. |
| RG7 | Une demande `PENDING` est annulable librement. Une demande `ACCEPTED` est annulable jusqu'à 24 heures avant l'heure prévue; ensuite l'annulation est refusée. |
| RG10 | Un contenu correspondant à un terme interdit configuré est bloqué. La configuration par défaut n'invente aucune liste. |
| RG11–RG13 | La modération est progressive et configurable; les incidents sont tracés et notifiés. Les sanctions sérieuses nécessitent une revue humaine et une contestation est disponible. Les seuils et durées restent à valider; aucune suspension automatique n'est ajoutée. |
| RG14 | Un compte suspendu ne peut ni réserver ni publier un avis. Les contrôles sont exécutés côté serveur. |
| Notification | Chaque changement de statut d'une réservation produit une notification pour le client. |
| Paiement | Le paiement de la prestation s'effectue hors plateforme. |

Les statuts sont conservés dans le code sous leurs identifiants anglais : `PENDING`, `ACCEPTED`, `REFUSED`, `CANCELLED`, `COMPLETED`. Les libellés de présentation peuvent être traduits.

## 10. Cas d'utilisation

1. Consulter le catalogue sans authentification.
2. Rechercher un service et filtrer les résultats.
3. Visualiser les services sur carte ou saisir une zone manuellement.
4. Consulter le détail d'un service, d'un fournisseur et ses avis.
5. S'inscrire puis attendre la décision administrative.
6. S'authentifier, se déconnecter ou réinitialiser son mot de passe.
7. Modifier son profil et ses préférences.
8. Créer une réservation, consulter son état et l'annuler si autorisé.
9. Lire les notifications associées aux événements du compte et des demandes.
10. Publier un avis après une prestation terminée.
11. Interroger le chatbot prédéfini.
12. Signaler un fournisseur et contester un blocage de contenu.

## 11. Diagramme de cas d'utilisation UML

Le diagramme PlantUML, directement générable, est dans [`diagrammes/cas-utilisation-client.puml`](./diagrammes/cas-utilisation-client.puml). Il distingue le Visiteur, le Client et les rôles externes limités aux stubs, et représente les vérifications serveur partagées des opérations sensibles.

## 12. Diagramme de classes UML

Le diagramme PlantUML complet et aligné sur les entités JPA et le schéma MySQL est dans [`diagrammes/classes-client.puml`](./diagrammes/classes-client.puml). Il représente les relations JPA et les clés étrangères SQL stockées comme identifiants primitifs, sans inventer des associations JPA absentes du code.

## 13. Modèle de données

| Table | Rôle et liens principaux |
|---|---|
| `user_account` | Compte, coordonnées uniques, hash de mot de passe, rôle, statut, version de jeton. |
| `client_profile` | Profil client, langue, thème, adresse et préférence de rappel; référence unique vers `user_account`. |
| `provider_profile` | Profil fournisseur partagé, domaine, zone et coordonnées optionnelles. |
| `service_category` | Catégorie active/inactive gérée par l'administrateur. |
| `service_offering` | Service associé à un fournisseur et à une catégorie; prix, disponibilité et zone. |
| `provider_availability` | Plages temporelles du fournisseur, intervalle contrôlé par contrainte SQL. |
| `appointment` | Demande, références SQL vers client, fournisseur et service, horaire et état. |
| `review` | Avis lié de façon unique à une réservation, au client et au fournisseur; note 1–5. |
| `notification` | Notification destinée à un compte; lien facultatif vers une réservation. |
| `moderation_incident` | Journal des blocages et signalements, état de revue et décision. |
| `moderation_appeal` | Contestation d'un incident. |
| `password_reset_token` | Empreinte unique d'un jeton temporaire à usage unique. |
| `chatbot_config` | Configuration du chatbot par langue. |
| `conversation` | Métadonnées de conversation et références facultatives au client/chatbot. |

Le schéma ne crée pas de table `sanction` séparée : le CDC ne fixe ni modèle de sanction ni barème; les décisions de modération sont tracées dans `moderation_incident`. Les messages du chatbot ne sont pas persistés; `conversation` ne contient que les métadonnées. La zone est portée par les profils/service et n'est pas dupliquée dans une table dédiée. Les définitions exécutables figurent dans [`backend/src/main/resources/db/migration/V1__create_client_domain.sql`](../backend/src/main/resources/db/migration/V1__create_client_domain.sql).

## 14. Architecture technique

Le Web Angular communique avec l'API REST Spring Boot. Le backend sépare API/controller/DTO, services métier, repositories, entités et sécurité. Flyway crée le schéma MySQL. Le package `sharedstub` contient uniquement les modèles partagés et les endpoints nécessaires à la démonstration. La version mobile Flutter est une phase ultérieure, non incluse dans cette livraison.

## 15. Technologies utilisées

- Frontend Web : Angular 20, TypeScript strict, `ngx-translate`, Leaflet et OpenStreetMap.
- Backend : Java 21, Spring Boot 3, Spring Security, JWT, BCrypt, validation Jakarta et springdoc OpenAPI.
- Données : MySQL et migrations Flyway; H2 pour les tests backend exécutés actuellement.
- Tests : JUnit 5, Mockito, MockMvc, Jasmine/Karma et vérification conditionnelle MySQL documentée.
- Outils de livraison : Git, GitHub Actions et Docker Compose (Docker est absent de la machine vérifiée).

## 16. Contraintes techniques et fonctionnelles

- Seuls les comptes Client approuvés et non suspendus peuvent effectuer les actions protégées; le garde Angular n'est qu'une aide UX, l'API fait foi.
- Les données du compte et les réservations sont isolées par utilisateur côté serveur.
- Les termes interdits et sanctions ne sont pas définis arbitrairement; une validation du propriétaire est nécessaire avant activation d'une politique.
- Le fuseau horaire métier, la taxonomie définitive, le délai/canal des rappels et les disponibilités de production restent à préciser.
- Les endpoints fournisseur/administrateur fournis sont des stubs techniques, sans interface complète.
- La procédure d'intégration MySQL est fournie; ce test n'a pas été exécuté sur la machine faute de serveur MySQL ou Docker.

## 17. Critères de validation et résultats attendus

- Le Visiteur consulte et filtre les services, ainsi que les fiches et avis publics.
- Un compte en attente/refusé/suspendu ne peut pas accéder aux opérations Client protégées; les rôles non-Client sont refusés.
- Un Client approuvé peut créer une demande si le service et le créneau sont disponibles; il consulte le détail et reçoit une notification de chaque changement d'état.
- L'annulation suit les deux fenêtres définies; un avis avant `COMPLETED` ou un doublon est rejeté; un contenu interdit configuré n'est pas publié.
- Les formulaires appliquent validation et retours d'erreur; les états de chargement, erreur et liste vide sont visibles.
- Les vues principales sont accessibles par routes dédiées, responsive, traduites et adaptées au RTL.
- `mvn verify`, `npm run test:ci` et `npm run build` doivent être exécutés avant livraison; les commandes réellement exécutées et leurs résultats sont consignés dans [`conformite.md`](./conformite.md).
