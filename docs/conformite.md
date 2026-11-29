# Conformité aux consignes du professeur

État vérifié le 29 novembre 2026. `OK` signifie que les fichiers ou comportements demandés sont présents et qu'une preuve locale vérifiable est indiquée. `Partiel` signale une validation ou un prérequis encore bloqué; les limitations ne sont pas assimilées à une validation réussie.

| Exigence | Statut | Preuve |
|---|---|---|
| **1. Technologies —** Frontend Angular séparé du backend Spring Boot/Java et API REST | OK | [frontend/package.json](../frontend/package.json), [backend/pom.xml](../backend/pom.xml), contrôleurs sous [backend/src/main/java/tn/services/client/api](../backend/src/main/java/tn/services/client/api) |
| **1. Technologies —** Java 21 et Angular 20 | OK | `mvn verify` compile avec `release 21`; `npm run build` compile le frontend Angular; versions dans les manifestes ci-dessus |
| **1. Technologies —** MySQL, Git et GitHub | Partiel | Schéma MySQL/Flyway dans [V1__create_client_domain.sql](../backend/src/main/resources/db/migration/V1__create_client_domain.sql); dépôt Git local présent sur `develop`, mais `git remote -v` ne retourne aucun remote GitHub |
| **2. Périmètre Client uniquement —** pas d'interfaces complètes Fournisseur/Admin; stubs limités au nécessaire | OK | package [sharedstub](../backend/src/main/java/tn/services/client/sharedstub), contrôleurs d'approbation et de transition fournisseur documentés dans [api.md](./api.md); aucune page Angular d'administration/fournisseur |
| **3A. Compte —** inscription et approbation, connexion/déconnexion, profil, changement/récupération du mot de passe, rôles/statuts | Partiel | [AuthController.java](../backend/src/main/java/tn/services/client/api/AuthController.java), [PasswordResetController.java](../backend/src/main/java/tn/services/client/api/PasswordResetController.java), [ClientProfileController.java](../backend/src/main/java/tn/services/client/api/ClientProfileController.java); l'envoi effectif du courriel de récupération nécessite une configuration SMTP |
| **3B. Recherche —** catégorie, zone, disponibilité, note, tri, fiche fournisseur/service et avis | OK | [ServiceCatalogService.java](../backend/src/main/java/tn/services/client/service/ServiceCatalogService.java), [ServiceCatalogController.java](../backend/src/main/java/tn/services/client/api/ServiceCatalogController.java), [ClientFlowIntegrationTest.java](../backend/src/test/java/tn/services/client/ClientFlowIntegrationTest.java) |
| **3C. Carte —** fournisseurs cartographiés, localisation sur consentement explicite et recherche manuelle de zone | OK | [service-map-page.component.ts](../frontend/src/app/pages/service-map-page.component.ts) ne demande la géolocalisation qu'après clic; zone manuelle disponible; [service-map.component.ts](../frontend/src/app/components/service-map.component.ts) affiche les coordonnées existantes |
| **3D. Réservations —** demande, suivi, statuts, annulation et notification par changement | OK | [AppointmentService.java](../backend/src/main/java/tn/services/client/service/AppointmentService.java), [NotificationService.java](../backend/src/main/java/tn/services/client/service/NotificationService.java), tests de flux et d'annulation dans [ClientFlowIntegrationTest.java](../backend/src/test/java/tn/services/client/ClientFlowIntegrationTest.java) |
| **3E. Avis —** note/commentaire après prestation terminée, prévention des doublons et blocage configuré | OK | [ReviewService.java](../backend/src/main/java/tn/services/client/service/ReviewService.java), [ReviewServiceTest.java](../backend/src/test/java/tn/services/client/ReviewServiceTest.java), scénarios RG5/RG10 dans [ClientFlowIntegrationTest.java](../backend/src/test/java/tn/services/client/ClientFlowIntegrationTest.java) |
| **3F. Chatbot —** réponses prédéfinies, interface remplaçable, recommandations catégorie/zone/disponibilité/note et modération | OK | [ChatbotResponseProvider.java](../backend/src/main/java/tn/services/client/service/ChatbotResponseProvider.java), [ChatbotService.java](../backend/src/main/java/tn/services/client/service/ChatbotService.java), test de recommandation disponible/catégorie/zone dans [ClientFlowIntegrationTest.java](../backend/src/test/java/tn/services/client/ClientFlowIntegrationTest.java) |
| **3G. Signalements/modération —** signaler, consulter les incidents et contester; règles de sanction configurables | Partiel | API Client et journal dans [ClientModerationController.java](../backend/src/main/java/tn/services/client/api/ClientModerationController.java), [ModerationIncidentService.java](../backend/src/main/java/tn/services/client/service/ModerationIncidentService.java); l'interface d'administration de revue/sanction est hors périmètre et les politiques de gravité/durée restent à valider |
| **3H. Notifications —** événements d'inscription, réservation et modération | OK | [RegistrationApprovalService.java](../backend/src/main/java/tn/services/client/service/RegistrationApprovalService.java), [AppointmentService.java](../backend/src/main/java/tn/services/client/service/AppointmentService.java), [ModerationIncidentService.java](../backend/src/main/java/tn/services/client/service/ModerationIncidentService.java) créent les notifications correspondantes |
| **4. Angular —** les 20 écrans demandés sont accessibles par route dédiée | OK | Routes de [app.routes.ts](../frontend/src/app/app.routes.ts), écrans dans [frontend/src/app/pages](../frontend/src/app/pages). Aucun écran demandé ne manque. Les routes inscription/connexion réutilisent un composant commun. |
| **4. Angular —** validation, états réseau/vide/erreur, protection des routes, responsive et accessibilité | Partiel | Validation formulaire testée dans [auth-page.component.spec.ts](../frontend/src/app/pages/auth-page.component.spec.ts); rôle testé dans [client.guard.spec.ts](../frontend/src/app/core/client.guard.spec.ts); états présents dans les pages pilotées par API. La couverture automatisée ne vérifie pas chaque état de chaque écran et aucun audit d'accessibilité complet n'a été exécuté. |
| **5. Base MySQL —** modèle relationnel, clés et migration | OK | [V1__create_client_domain.sql](../backend/src/main/resources/db/migration/V1__create_client_domain.sql), entités sous [backend/src/main/java/tn/services/client/domain](../backend/src/main/java/tn/services/client/domain) et [sharedstub/domain](../backend/src/main/java/tn/services/client/sharedstub/domain) |
| **5. Base MySQL —** test réel contre MySQL/Testcontainers | Partiel | [MySqlSchemaIntegrationTest.java](../backend/src/test/java/tn/services/client/MySqlSchemaIntegrationTest.java) existe mais est conditionnel et a été ignoré faute de Docker/serveur MySQL; procédure reproductible dans [tests-mysql.md](./tests-mysql.md) |
| **6. UML —** diagramme de classes aligné sur entités JPA et schéma SQL | OK | [classes-client.puml](./diagrammes/classes-client.puml); PlantUML 1.2025.10 exécuté en mode `-checkonly`, code retour 0 |
| **6. UML —** diagramme de cas d'utilisation en PlantUML | OK | [cas-utilisation-client.puml](./diagrammes/cas-utilisation-client.puml); PlantUML 1.2025.10 exécuté en mode `-checkonly`, code retour 0 |
| **7. CDC Client —** document français académique avec les 17 sections demandées | OK | [cahier-des-charges-client.md](./cahier-des-charges-client.md), sections numérotées 1 à 17 |
| **8. Arborescence —** structure réelle backend et frontend documentée | OK | [arborescence.md](./arborescence.md); les répertoires sont décrits selon le code existant, sans inventer des packages `entities`, `features` ou `shared` |
| **9. API REST —** endpoints avec méthode, URL, payload, réponse, erreurs et autorisations | OK | [api.md](./api.md) couvre les 28 mappings HTTP des contrôleurs API et les deux flux `shared-stub` |
| **10. Tests —** backend, règles RG4/RG5/RG7/RG10/RG14, rôles et validation frontend | OK | `mvn clean verify`: 13 tests déclarés, 12 réussis, 0 échec/erreur et 1 test MySQL conditionnel ignoré; `npm run test:ci`: 8 succès; preuves dans les tests backend [ClientFlowIntegrationTest.java](../backend/src/test/java/tn/services/client/ClientFlowIntegrationTest.java) et Angular [client.guard.spec.ts](../frontend/src/app/core/client.guard.spec.ts), [auth-page.component.spec.ts](../frontend/src/app/pages/auth-page.component.spec.ts). Les scénarios exécutés passent de 7 à 12 côté backend et de 2 à 8 côté frontend; aucun pourcentage de couverture de lignes n'est configuré. |
| **10. Tests —** build de production frontend et backend | OK | `mvn verify` : `BUILD SUCCESS`; `npm run build` : génération Angular réussie |
| **11. Méthode —** travail progressif, commandes et résultats explicités | OK | Les correctifs ont été appliqués et vérifiés par étapes; commandes finales et résultats consignés ci-dessous. Aucun test non lancé n'est présenté comme réussi. |
| **12. Analyse initiale —** périmètre, fonctionnalités, acteurs, règles, entités, relations et architecture | OK | [cahier-des-charges-client.md](./cahier-des-charges-client.md), [classes-client.puml](./diagrammes/classes-client.puml), [cas-utilisation-client.puml](./diagrammes/cas-utilisation-client.puml), [arborescence.md](./arborescence.md) |

## Liste des 20 écrans demandés

| Nº | Écran | Route |
|---:|---|---|
| 1 | Accueil | `/` |
| 2 | Inscription | `/register` |
| 3 | Connexion | `/login` |
| 4 | Récupération du mot de passe | `/reset-password` |
| 5 | Tableau de bord Client | `/dashboard` |
| 6 | Recherche des services | `/search` |
| 7 | Résultats et filtres | `/search/results` |
| 8 | Carte des fournisseurs | `/map` |
| 9 | Détail fournisseur | `/providers/:providerId` |
| 10 | Détail service | `/services/:serviceId` |
| 11 | Création réservation | `/bookings/new/:serviceId` |
| 12 | Mes réservations | `/bookings` |
| 13 | Détail réservation | `/bookings/:appointmentId` |
| 14 | Mes évaluations | `/reviews` |
| 15 | Création d'un avis | `/reviews/new/:appointmentId` |
| 16 | Chatbot | `/chatbot` |
| 17 | Notifications | `/notifications` |
| 18 | Signalement | `/report/:targetType/:targetId` |
| 19 | Profil Client | `/profile` |
| 20 | Modification du profil | `/profile/edit` |

## Commandes exécutées et résultats

| Commande | Résultat observé |
|---|---|
| `& 'C:\Users\Amal\.maven\maven-3.10.2\bin\mvn.cmd' -f backend\pom.xml verify` | Premier essai après le changement chatbot : échec sur un helper Java placé au mauvais niveau; correction appliquée, puis compilation propre exécutée ci-dessous. |
| `& 'C:\Users\Amal\.maven\maven-3.10.2\bin\mvn.cmd' -f backend\pom.xml clean verify` | Réussi : `BUILD SUCCESS`; 13 tests déclarés, 12 réussis, 0 échec/erreur, 1 test MySQL ignoré car il est conditionnel. |
| Depuis `frontend\`: `npm run test:ci` (premiers essais) | Échec initial : un mock de test ne fournissait pas `logoutError`; le test du formulaire ne synchronisait pas les modèles Angular et l'état de validation. Mock et test corrigés. |
| Depuis `frontend\`: `npm run test:ci` (exécution finale) | Réussi après correction : 8 tests, 8 succès. |
| Depuis `frontend\`: `npm run build` | Réussi : application Angular de production générée dans `frontend/dist/services-client`. |
| `Get-Content frontend\public\i18n\fr.json -Raw \| ConvertFrom-Json`; idem pour `ar.json` | Réussi : les deux fichiers de traduction sont des JSON valides. |
| `mvn dependency:get -Dartifact=net.sourceforge.plantuml:plantuml:1.2025.10` | Échec de résolution des métadonnées Maven; aucun manifeste du projet n'a été modifié. Repli sur le téléchargement direct temporaire ci-dessous. |
| `curl.exe -fL https://repo.maven.apache.org/maven2/net/sourceforge/plantuml/plantuml/1.2025.10/plantuml-1.2025.10.jar -o $env:TEMP\plantuml-1.2025.10.jar`; puis `java -jar $env:TEMP\plantuml-1.2025.10.jar -checkonly docs\diagrammes\classes-client.puml docs\diagrammes\cas-utilisation-client.puml` | Réussi : les deux diagrammes sont syntaxiquement valides; le JAR temporaire a été supprimé après la vérification. |

## Écarts et prérequis non levés

- Pas de remote GitHub configuré : aucune URL de dépôt public, CI distante ou publication GitHub Pages n'est vérifiable.
- Docker et serveur MySQL absents : l'intégration MySQL réelle n'a pas été exécutée. Le test H2/Flyway réussi ne constitue pas un résultat MySQL; voir [tests-mysql.md](./tests-mysql.md).
- Le projet Flutter n'est pas créé, conformément à l'ordre de livraison Web puis mobile; cette phase ne fait pas partie des exigences 1–12 évaluées ici.
- L'envoi de récupération par courriel requiert une configuration SMTP; les réglages hébergeur, secrets et déploiement public restent à faire.
- Les termes interdits, gravités et durées de sanction ne sont pas fixés arbitrairement; ils demeurent à valider par la propriétaire.
- Les captures finales d'une application reliée à MySQL ne sont pas fournies, car aucun parcours intégré MySQL/Docker n'a été exécuté.
