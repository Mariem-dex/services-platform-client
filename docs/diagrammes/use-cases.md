# Cas d'utilisation — périmètre Client

```mermaid
flowchart LR
  Visitor[Visiteur]
  Client[Client approuvé]
  Admin[Administrateur — stub]
  Provider[Fournisseur — stub]
  Visitor --> UC1((Consulter les services))
  Visitor --> UC2((Rechercher un service))
  Visitor --> UC3((Créer un compte))
  Client --> UC4((S'authentifier))
  Client --> UC5((Gérer son profil))
  Client --> UC2
  Client --> UC6((Consulter le détail fournisseur))
  Client --> UC7((Demander une réservation))
  Client --> UC8((Suivre / annuler une demande))
  Client --> UC9((Consulter les notifications))
  Client --> UC10((Évaluer une prestation terminée))
  Client --> UC11((Obtenir une orientation du chatbot))
  Client --> UC14((Signaler un fournisseur))
  Client --> UC15((Contester un blocage de contenu))
  Admin --> UC12((Valider / refuser une inscription))
  Provider --> UC13((Répondre à une réservation))
  UC3 -. validation préalable .-> UC12
  UC7 -. client approuvé requis .-> UC4
  UC10 -. prestation COMPLETED requise .-> UC8
  UC14 -. revue humaine .-> Admin
  UC15 -. décision de modération .-> Admin
```

Les actes de gestion Fournisseur et Administrateur restent hors périmètre applicatif; seules les interactions indiquées en stubs permettent de tester le flux Client.
