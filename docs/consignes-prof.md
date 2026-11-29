# Projet : Développement complet de la partie CLIENT – Plateforme de mise en relation entre clients et fournisseurs de services

Agis comme un ingénieur logiciel senior, architecte backend, développeur frontend et expert en conception UML.

Je travaille sur un projet universitaire intitulé :

**Plateforme Web et mobile de mise en relation entre clients et fournisseurs de services.**

Je souhaite développer exclusivement la PARTIE CLIENT, de manière professionnelle, complète, fonctionnelle et cohérente avec le cahier des charges fourni en pièce jointe.

Tu dois analyser intégralement le cahier des charges avant de commencer. Il constitue la référence principale du projet. Ne modifie pas les règles métier et n'invente pas de fonctionnalités incompatibles avec celui-ci.

## 1. Technologies obligatoires

Respecte les technologies définies dans le cahier des charges :

- Frontend Web : Angular.
- Backend : Spring Boot (Java).
- Base de données : MySQL.
- Communication : API REST.
- Architecture : frontend et backend séparés.
- Gestion du code : Git et GitHub.

Utilise une architecture propre, modulaire, maintenable et professionnelle.

## 2. Périmètre : Partie CLIENT uniquement

Développe toutes les fonctionnalités accessibles au CLIENT.

Ne développe pas les interfaces de gestion du fournisseur, de l'administrateur ou de l'administrateur SaaS.

Les autres acteurs peuvent intervenir indirectement dans les relations métier et les API nécessaires.

## 3. Backend – Spring Boot

Développe complètement le backend de la partie Client.

### A. Gestion du compte client
- Inscription d'un nouveau client.
- Connexion.
- Déconnexion.
- Modification du profil.
- Consultation des informations personnelles.
- Changement du mot de passe.
- Récupération du mot de passe.
- Gestion du statut du compte : en attente, validé, refusé, suspendu.
- Authentification sécurisée.
- Gestion des rôles et autorisations.

L'inscription doit respecter la règle de validation par l'administration prévue dans le cahier des charges.

### B. Recherche des fournisseurs
Permettre au client de :
- Rechercher un fournisseur par catégorie de service.
- Filtrer par localisation ou zone géographique.
- Filtrer par disponibilité.
- Filtrer par note.
- Trier par pertinence, proximité ou note.
- Consulter les résultats.
- Consulter les profils détaillés des fournisseurs.
- Consulter leurs services, descriptions et tarifs.
- Consulter leurs évaluations.

Prévoir les API REST nécessaires pour la recherche et les filtres.

### C. Géolocalisation et carte
- Afficher les fournisseurs sur une carte.
- Afficher leur localisation ou leurs zones d'intervention.
- Permettre la recherche par zone.
- Prévoir une solution de saisie manuelle si la géolocalisation échoue.
- Respecter le consentement du client pour la géolocalisation.

### D. Gestion des réservations
Le client doit pouvoir :
- Consulter les services d'un fournisseur.
- Envoyer une demande de réservation.
- Consulter ses demandes.
- Consulter les détails d'une réservation.
- Suivre le statut de chaque réservation.
- Annuler une réservation selon les règles de la plateforme.

Les statuts obligatoires sont :
- EN_ATTENTE
- ACCEPTEE
- REFUSEE
- ANNULEE
- TERMINEE

Chaque changement de statut doit générer une notification destinée au client.

### E. Évaluations et commentaires
- Autoriser le client à noter un fournisseur uniquement après une prestation terminée.
- Ajouter une note et un commentaire.
- Consulter les avis déjà publiés.
- Empêcher les évaluations abusives.
- Vérifier automatiquement les commentaires avant publication.
- Bloquer ou masquer les contenus inappropriés.

Un client ne doit pas pouvoir évaluer une prestation qui n'est pas terminée.

### F. Chatbot et recommandations
- Intégrer un chatbot d'assistance.
- Répondre aux questions fréquentes.
- Aider le client à identifier la catégorie de service recherchée.
- Recommander des fournisseurs selon la catégorie, la localisation, la disponibilité et les évaluations.
- Appliquer le système de modération aux messages du chatbot.

Prévoir une architecture permettant d'utiliser des réponses prédéfinies ou un service conversationnel externe.

### G. Signalements et modération
Le client doit pouvoir :
- Signaler un fournisseur.
- Signaler un avis ou un comportement inapproprié.
- Consulter les avertissements reçus.
- Être informé d'une éventuelle suspension.

Respecter le système de modération progressive prévu dans le cahier des charges.

### H. Notifications
Créer un système de notifications pour :
- Validation ou refus de l'inscription.
- Acceptation d'une réservation.
- Refus d'une réservation.
- Annulation.
- Fin d'une prestation.
- Avertissement ou sanction.
- Autres événements importants concernant le client.

## 4. Frontend – Angular

Créer une interface moderne, professionnelle, responsive et facile à utiliser.

Développer les pages suivantes :

1. Page d'accueil.
2. Page d'inscription client.
3. Page de connexion.
4. Page de récupération du mot de passe.
5. Tableau de bord client.
6. Page de recherche des services.
7. Page des résultats avec filtres.
8. Page de carte des fournisseurs.
9. Page de détails d'un fournisseur.
10. Page de détails d'un service.
11. Page de création d'une réservation.
12. Page de mes réservations.
13. Page de détails d'une réservation.
14. Page de mes évaluations.
15. Page de création d'un avis.
16. Interface chatbot.
17. Page de notifications.
18. Page de signalement.
19. Page de profil client.
20. Page de modification du profil.

### Design et expérience utilisateur
- Design moderne et professionnel.
- Interface responsive Desktop, Tablet et Mobile.
- Navigation simple.
- Sidebar ou navbar selon la page.
- Cartes de fournisseurs avec photos, notes, tarifs et informations.
- Formulaires avec validation.
- Messages d'erreur compréhensibles.
- Notifications visuelles.
- États de chargement.
- Pages vides avec messages explicatifs.
- Protection des routes selon l'authentification et le rôle.

Utiliser Angular Services pour communiquer avec les API REST et des modèles TypeScript bien structurés.

## 5. Base de données MySQL

Concevoir une base de données relationnelle cohérente avec les fonctionnalités client.

Identifier les tables nécessaires, leurs attributs, leurs clés primaires et étrangères.

Étudier notamment :
- users
- clients
- fournisseurs
- categories
- services
- reservations
- evaluations
- notifications
- signalements
- sanctions
- chatbot_messages
- zones_intervention

Ne crée pas inutilement des tables en double si une relation ou une structure existante permet de les éviter.

Fournir :
- Le modèle relationnel.
- Les relations entre les tables.
- Les cardinalités.
- Les scripts SQL ou les entités JPA.
- Les contraintes d'intégrité.

## 6. Diagramme de classes UML

Créer un diagramme de classes UML complet et professionnel pour la partie Client.

Le diagramme doit contenir :
- Les classes principales.
- Les attributs avec leurs types.
- Les méthodes importantes.
- Les associations.
- Les multiplicités.
- Les relations d'héritage si nécessaires.
- Les énumérations pour les statuts.

Fournir le diagramme en code PlantUML, directement exploitable pour générer une image.

Le diagramme doit correspondre réellement aux entités du backend Spring Boot et à la base de données.

## 7. Cahier des charges spécifique à la partie CLIENT

À partir du cahier des charges général fourni, rédiger un cahier des charges détaillé consacré exclusivement à la partie Client.

Il doit contenir :

1. Présentation générale.
2. Contexte et problématique.
3. Objectif principal.
4. Objectifs spécifiques.
5. Périmètre fonctionnel de la partie Client.
6. Identification des acteurs concernés.
7. Description détaillée des besoins fonctionnels.
8. Besoins non fonctionnels.
9. Règles de gestion.
10. Cas d'utilisation.
11. Diagramme de cas d'utilisation UML.
12. Diagramme de classes UML.
13. Modèle de données.
14. Architecture technique.
15. Technologies utilisées.
16. Contraintes techniques et fonctionnelles.
17. Critères de validation et résultats attendus.

Rédiger dans un français académique, clair et professionnel, adapté à un projet universitaire.

## 8. Architecture et organisation du code

Présenter l'arborescence complète des deux projets.

Backend :
- controllers
- services
- repositories
- entities
- DTOs
- security
- config
- exceptions
- enums

Frontend :
- core
- shared
- features
- services
- models
- guards
- interceptors

Respecter les bonnes pratiques Spring Boot et Angular.

## 9. API REST

Créer une documentation complète des endpoints nécessaires à la partie Client.

Pour chaque endpoint préciser :
- Méthode HTTP.
- URL.
- Description.
- Paramètres.
- Body JSON.
- Réponse JSON.
- Codes HTTP possibles.
- Autorisations nécessaires.

## 10. Tests et validation

Prévoir :
- Tests unitaires backend.
- Tests des services.
- Tests des controllers.
- Tests des API.
- Tests frontend Angular.
- Tests de validation des formulaires.
- Tests des règles métier.
- Tests des droits d'accès.

## 11. Méthode de travail obligatoire

Ne génère pas tout le code en une seule réponse.

Travaille progressivement, étape par étape.

Pour chaque étape :

1. Explique clairement ce qu'on va faire.
2. Donne les commandes nécessaires.
3. Indique exactement les dossiers et fichiers à créer.
4. Fournis le code complet de chaque fichier.
5. Explique où placer chaque code.
6. Explique comment exécuter le projet.
7. Donne les commandes pour tester.
8. Vérifie que l'étape fonctionne avant de passer à la suivante.

Ne saute aucune étape et ne donne jamais du code incomplet avec des parties remplacées par « ... ».

Si une information du cahier des charges reste à préciser, identifie-la clairement au lieu d'inventer une règle métier.

## 12. Première tâche

Commence par analyser le cahier des charges PDF fourni.

Ensuite, présente :

1. Le périmètre exact de la partie Client.
2. La liste complète des fonctionnalités.
3. Les acteurs et leurs interactions avec le client.
4. Les règles de gestion.
5. La liste des entités nécessaires.
6. Les relations et cardinalités.
7. Le diagramme de classes PlantUML.
8. L'architecture Backend et Frontend.
9. Le cahier des charges détaillé de la partie Client.

Attends ma validation avant de commencer le développement du code.

**Important :** Tout le développement doit rester cohérent avec le cahier des charges général. Le backend et le frontend doivent fonctionner ensemble réellement, et non être deux parties indépendantes avec des données fictives.