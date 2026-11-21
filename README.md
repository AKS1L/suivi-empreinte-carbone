# Suivi d'empreinte carbone

Application desktop JavaFX permettant de suivre, calculer et analyser son empreinte carbone personnelle.

## Présentation

Le projet vise à aider les utilisateurs à comprendre leur impact environnemental à travers le suivi de leurs activités quotidiennes, notamment :

- Transport
- Consommation énergétique
- Alimentation

L'application calcule les émissions de CO₂ équivalent (CO₂e), permet de définir des objectifs de réduction et présente des statistiques sous forme de tableaux de bord.

## Technologies utilisées

- **Java 21** — Langage de programmation
- **JavaFX 21** — Interface graphique
- **Maven** — Gestion du projet et des dépendances
- **MySQL** — Système de gestion de base de données
- **JDBC** — Accès aux données
- **JUnit 5** — Tests unitaires
- **BCrypt** — Sécurisation des mots de passe

## Fonctionnalités prévues

- Authentification et gestion des rôles
- Gestion des activités quotidiennes
- Calcul automatique des émissions de CO₂e
- Gestion des objectifs de réduction
- Tableau de bord et statistiques
- Génération de rapports

## Structure du projet

```text
suivi-empreinte-carbone/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/
    │   │   └── ma/emsi/carbone/
    │   └── resources/
    │       ├── fxml/
    │       ├── css/
    │       └── images/
    └── test/
        └── java/
```

## Prérequis

- JDK 21 ou supérieur
- Maven 3.9 ou supérieur
- MySQL 8 ou supérieur

## Exécution

Pour compiler le projet :

```bash
mvn clean compile
```

Pour lancer l'application :

```bash
mvn javafx:run
```

## État du projet

Projet académique en cours de développement.

## Auteurs

BOUSWIR Youness & KHARAS Nouamane — EMSI, filière 4IIR.
