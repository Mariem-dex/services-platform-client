# Decisions validées

Décisions confirmées par la propriétaire du projet et applicables à la réalisation de la partie Client.

## Périmètre

- Partie livrée ici : visiteur et client, couvrant MS4, MS8 (authentification), MS9, MS10, MS11 et MS12, ainsi que l'inscription, le profil, les notifications, la réservation et l'annulation.
- Les espaces Fournisseur, Administrateur et Admin SaaS sont réalisés par d'autres personnes. Seuls les composants `shared-stub` strictement nécessaires aux parcours Client sont inclus : modèles partagés, données de démonstration, compte admin seedé et endpoint minimal de validation d'inscription.
- L'application mobile Flutter est une adaptation simple des écrans Client essentiels, après le Web.

## Produit et règles

- Les inscriptions Client et Fournisseur requièrent une validation de l'Administrateur. Un refus est notifié.
- Un Client peut annuler librement une demande `PENDING`. Après acceptation, il peut annuler jusqu'à 24 heures avant l'heure prévue de la prestation.
- Seuls les Clients authentifiés, approuvés et non suspendus peuvent réserver ou publier un avis. Un avis est permis uniquement après une prestation `COMPLETED`.
- Tout changement d'état d'une réservation déclenche une notification.
- Un client peut signaler un fournisseur depuis sa fiche; le signalement est enregistré pour une revue humaine. Les sanctions restent administrées hors du périmètre Client.
- Le paiement de la prestation se fait hors plateforme. Le fournisseur paie une seule formule d'abonnement : 300 DT pour trois mois. Le taux de commission reste configurable.
- Le chatbot utilise des réponses prédéfinies derrière une interface remplaçable.
- Les catégories sont administrables. La modération est progressive et configurable, les décisions lourdes nécessitent une revue humaine, et la contestation est disponible dans l'application.
- La disponibilité est représentée par des plages horaires; les services de démonstration utilisent des plages temporaires UTC. La politique de fuseau horaire et le calendrier fournisseur de production restent à préciser.

## Langues, interface et cartographie

- Langues : français et arabe, avec prise en charge RTL dès le début.
- Les identifiants, classes et noms de code sont en anglais.
- Les maquettes reçues définissent les écrans Splash, Authentification (téléphone/e-mail, mot de passe, mot de passe oublié), Inscription (type Client/Fournisseur), Profil (informations, langue, thème, rappel de rendez-vous) et Notifications (aujourd'hui/cette semaine).
- Recherche, filtres, carte, détail fournisseur, réservation, demandes, avis et chatbot suivent le même style.
- Carte OpenStreetMap avec Leaflet et repli sur la saisie manuelle de la zone.

## Socle technique

- Java 21, Spring Boot 3, Spring Security/JWT, BCrypt, validation serveur, rôles `VISITOR`, `CLIENT`, `PROVIDER`, `ADMIN`, `ADMIN_SAAS`.
- Angular 20, TypeScript strict, `ngx-translate`, responsive et accessible.
- MySQL avec Flyway; API documentée par springdoc OpenAPI.
- Tests serveur JUnit 5, Mockito et MockMvc; tests frontend; Docker/Compose; CI GitHub Actions.
- Architecture backend en couches controller/service/repository/DTO/mapper; aucune entité JPA exposée.
- Aucune clé ni aucun secret ne doit être commité; `.env.example` documente la configuration.

## Livraison et déploiement

- Dépôt monorepo : `backend/`, `frontend/`, `mobile/`, `docs/`, `.github/workflows/` et `docker-compose.yml`.
- Frontend prévu sur GitHub Pages avec base-href et repli SPA. Backend et MySQL prévus sur l'hébergement gratuit le plus simple qui accepte Docker; ses limites seront documentées.
- Si le déploiement hébergé n'est pas réalisable sans comptes/identifiants de la propriétaire, fournir le mode démo local Docker Compose et les étapes manuelles.
- Branches souhaitées : `main`, `develop`, `feature/*`; commits atomiques conventionnels.

## Éléments du CDC à confirmer avant paramétrage

Le CDC laisse explicitement les termes interdits, leur gravité et les durées de suspension à préciser. Aucun terme, seuil ou délai n'est fixé dans ce document; ne pas en inventer. Les détails et questions en attente sont consignés dans `ecarts-et-precisions.md`.
