# Écarts et précisions par rapport au cahier des charges

Le cahier des charges est la source de vérité fonctionnelle. Les décisions utilisateur ci-dessous précisent certains points sans modifier le besoin d'origine.

## Précisions validées

| Sujet | Cahier des charges | Décision validée |
|---|---|---|
| Validation des inscriptions | La validation des clients et fournisseurs était à confirmer. | Validation admin requise pour les deux types de compte. |
| Annulation | Le CDC renvoie à des règles à définir. | Annulation libre à l'état `PENDING`; après acceptation, possible jusqu'à 24 h avant la prestation. |
| Paiement du service | Les modalités étaient ouvertes. | Paiement de la prestation hors plateforme. |
| Langues | Non définies. | Français et arabe, avec RTL dès le début. |
| Chatbot | Service avancé ou réponses prédéfinies à choisir. | Réponses prédéfinies derrière une interface remplaçable. |
| Cartographie | API à choisir. | OpenStreetMap/Leaflet avec saisie manuelle de zone en repli. |
| Abonnement fournisseur | Le CDC prévoyait abonnements et commission, avec paramètres à définir. | Une formule de 300 DT/3 mois; commission configurable. |
| Périmètre d'implémentation | Le CDC décrit aussi les fonctions Fournisseur, Administrateur et SaaS. | Seule la partie Client est réalisée; les autres rôles n'existent que comme stubs nécessaires aux parcours de bout en bout. |

## Écarts ou ambiguïtés restant à traiter

1. **Modération (CDC 4.3, 6.7 et 13)** : la liste des termes interdits, leur gravité, les seuils de récidive et les durées de suspension restent inconnus. Le CDC propose un avertissement initial et une suspension progressive, sans valeurs. Les décisions lourdes doivent rester humaines et les sanctions contestables. Ces paramètres nécessitent une validation avant de configurer une politique par défaut.
2. **Signalement (CDC 5.1 et 5.3)** : un client peut envoyer un signalement vers une file de revue humaine; le formulaire Web livré signale un fournisseur depuis sa fiche. Les cibles API sont structurées pour fournisseur, avis, compte ou réservation, mais les écrans de signalement des autres cibles et le traitement administratif sont hors du périmètre Client.
3. **Catégories et disponibilités** : aucune taxonomie ni calendrier fournisseur définitif n'est fourni. Le modèle distingue les catégories gérées par l'administration et les plages de disponibilité; seul un jeu de démonstration (catégorie Plomberie, plages UTC quotidiennes sur deux semaines) est semé. Ces valeurs ne définissent pas une offre métier réelle.
4. **Rappel de rendez-vous** : la maquette mentionne un rappel, mais ne fixe ni délai ni canal. La préférence client est enregistrée; aucune notification planifiée n'est activée sans validation.
5. **Hébergement et publication** : aucun dépôt distant, compte GitHub ou compte d'hébergeur n'est configuré dans l'environnement. Les workflows et le mode local sont préparés; le déploiement réel nécessite les accès et secrets de la propriétaire.
6. **Outillage local** : Java 21, Node.js, Angular CLI et Git sont présents. Maven est disponible dans `C:\Users\Amal\.maven` mais pas dans le `PATH`; Docker et Flutter ne sont pas installés.

## Questions bloquantes avant la politique de modération

- Quelle liste de termes doit être bloquée, dans quelles langues et avec quels niveaux de gravité?
- Quel barème exact appliquer (première infraction, récidives, durée de suspension, cas grave)? Recommandation : appliquer le blocage de contenu et enregistrer l'incident, avertir à la première infraction, puis laisser toute suspension à une revue humaine jusqu'à validation d'un barème.
- Quel canal, délai et texte doivent être utilisés pour les rappels de rendez-vous?
- Quelle taxonomie de catégories et quel fuseau horaire doivent être utilisés en production?

Ces choix n'empêchent pas la préparation du socle, mais doivent être résolus avant de livrer une politique de modération complète ou la fonction de signalement.
