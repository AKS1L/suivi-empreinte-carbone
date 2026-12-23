# Suivi d'empreinte carbone

Application de bureau JavaFX pour suivre, calculer et analyser son empreinte carbone personnelle à partir de ses activités quotidiennes.

Projet réalisé dans le cadre du mini-projet « Java avancé » à l'EMSI (filière 4IIR).

## Fonctionnalités

- **Authentification** : inscription et connexion, mots de passe chiffrés avec BCrypt.
- **Gestion des rôles** : deux rôles, USER et ADMIN (voir ci-dessous).
- **Activités** : saisie, modification et suppression d'une activité (catégorie, quantité, unité, date).
- **Calcul automatique** des émissions en kg CO₂e : quantité × facteur d'émission, arrondi à 4 décimales.
- **Objectifs de réduction** : définition d'une valeur cible sur une période, avec suivi de son statut (en cours, atteint, non atteint, annulé).
- **Tableau de bord** : répartition des émissions par catégorie, évolution journalière et progression des objectifs.
- **Rapports** : génération d'un rapport pour une période, avec export au format CSV.
- **Référentiel** (ADMIN) : gestion des catégories et des facteurs d'émission.

## Rôles

| Rôle | Accès |
|------|-------|
| **USER** | Ses activités, ses objectifs, son tableau de bord et ses rapports. |
| **ADMIN** | Toutes les fonctions de l'USER, plus la gestion du référentiel (catégories et facteurs d'émission). |

Le menu **Référentiel** n'est visible que pour l'ADMIN.

## Technologies

| Technologie | Version | Rôle |
|-------------|---------|------|
| Java | 21 | Langage |
| JavaFX | 21.0.8 | Interface graphique |
| AtlantaFX | 2.0.1 | Thème visuel |
| Ikonli | 12.3.1 | Icônes |
| Hibernate (JPA / Jakarta Persistence) | 6.6.15 / 3.1 | Persistance des données |
| MySQL Connector/J | 9.5.0 | Pilote JDBC MySQL |
| jBCrypt | 0.4 | Hachage des mots de passe |
| Lombok | 1.18.42 | Réduction du code répétitif |
| JUnit 5 | 5.12.2 | Tests automatisés |
| Maven | 3.9+ | Construction et dépendances |

## Architecture

L'application suit une architecture en couches. Chaque couche ne communique qu'avec la couche immédiatement inférieure.

```text
Vues FXML  →  Contrôleurs  →  Services  →  Repositories  →  JPA (Hibernate)  →  MySQL
```

| Couche | Package | Responsabilité |
|--------|---------|----------------|
| Vues | `src/main/resources/fxml` | Mise en page des écrans (FXML) et styles (`css/app.css`). |
| Contrôleurs | `controller` | Gestion des actions de l'utilisateur et affichage des résultats. |
| Services | `service` | Règles métier : validation, calcul des émissions, objectifs, rapports, authentification. |
| Repositories | `repository` | Accès aux données (`GenericRepository` et un repository par entité). |
| Modèle | `model` | Entités JPA correspondant aux tables de la base. |
| Configuration | `config`, `session` | Connexion JPA (`JpaUtil`) et session de l'utilisateur connecté. |
| Utilitaires | `util` | Navigation entre écrans, export CSV, tâches asynchrones. |

## Structure du projet

```text
suivi-empreinte-carbone/
├── database/
│   ├── README.md              Mise en place de la base de données
│   ├── schema.sql             Création des 7 tables
│   └── seed.sql               Données de départ (rôles, catégories, facteurs)
├── src/
│   ├── main/
│   │   ├── java/ma/emsi/carbone/
│   │   │   ├── MainApp.java   Point d'entrée de l'application
│   │   │   ├── config/        Connexion JPA (JpaUtil)
│   │   │   ├── controller/    Contrôleurs des écrans
│   │   │   ├── model/         Entités JPA
│   │   │   ├── repository/    Accès aux données
│   │   │   ├── service/       Logique métier
│   │   │   ├── session/       Session de l'utilisateur connecté
│   │   │   ├── ui/            Éléments graphiques
│   │   │   └── util/          Outils (navigation, CSV, asynchrone)
│   │   └── resources/
│   │       ├── META-INF/persistence.xml
│   │       ├── css/app.css
│   │       ├── fxml/          Écrans FXML
│   │       └── db.properties.example
│   └── test/java/ma/emsi/carbone/   Tests JUnit
├── .gitignore
├── pom.xml
└── README.md
```

## Prérequis

- JDK 21 ou supérieur
- Maven 3.9 ou supérieur
- MySQL 8.4 (ou une version 8 compatible)
- MySQL Workbench (recommandé)

## Installation

### 1. Créer la base de données

Dans MySQL Workbench, exécuter dans l'ordre :

```sql
SOURCE chemin/vers/database/schema.sql;
SOURCE chemin/vers/database/seed.sql;
```

Le script `seed.sql` ne doit être exécuté qu'une seule fois, sur une base nouvellement créée.

### 2. Créer l'utilisateur MySQL de l'application

Chaque développeur crée son propre compte local, avec un mot de passe personnel :

```sql
CREATE USER 'carbone_app'@'localhost' IDENTIFIED BY 'VOTRE_MOT_DE_PASSE';

GRANT SELECT, INSERT, UPDATE, DELETE
ON suivi_carbone.*
TO 'carbone_app'@'localhost';
```

### 3. Configurer la connexion Java

Copier le fichier d'exemple, puis renseigner le mot de passe :

```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```

```properties
db.url=jdbc:mysql://localhost:3307/suivi_carbone
db.username=carbone_app
db.password=VOTRE_MOT_DE_PASSE
```

Le fichier `db.properties` contient des identifiants : il ne doit jamais être versionné. Il est ignoré par Git.

> Adapter le port (`3307` dans l'exemple) à celui de votre serveur MySQL.

## Lancer le projet

Compiler :

```bash
mvn clean compile
```

Lancer l'application :

```bash
mvn javafx:run
```

## Tests

```bash
mvn clean test
```

Les tests couvrent la connexion à la base, les repositories (activités, catégories, facteurs, objectifs, rapports, rôles, utilisateurs) et le calcul des émissions. Le test de connexion confirme que Java accède bien à MySQL.

## Auteurs

- **BOUSWIR Youness**
- **KHARAS Nouamane**

EMSI — filière 4IIR, année universitaire 2026-2027.
Encadrée par Pr. Hanae SBAI.
