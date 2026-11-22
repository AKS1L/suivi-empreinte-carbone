
-- ============================================================
-- Projet : Suivi d'empreinte carbone
-- Database : MySQL 8.4
-- Architecture : 7 tables
-- Engine : InnoDB
-- Charset : utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS suivi_carbone
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE suivi_carbone;

SET NAMES utf8mb4;

-- ============================================================
-- 1. ROLE
-- ============================================================

CREATE TABLE IF NOT EXISTS role (
    id_role INT NOT NULL AUTO_INCREMENT,
    nom_role VARCHAR(30) NOT NULL,
    description VARCHAR(255) NULL,

    CONSTRAINT pk_role PRIMARY KEY (id_role),
    CONSTRAINT uq_role_nom UNIQUE (nom_role)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. UTILISATEUR
-- mot_de_passe contains a BCrypt hash, never plaintext
-- ============================================================

CREATE TABLE IF NOT EXISTS utilisateur (
    id_utilisateur INT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    date_inscription DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_role INT NOT NULL,

    CONSTRAINT pk_utilisateur PRIMARY KEY (id_utilisateur),
    CONSTRAINT uq_utilisateur_email UNIQUE (email),

    CONSTRAINT fk_utilisateur_role
        FOREIGN KEY (id_role)
        REFERENCES role (id_role)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_utilisateur_email
        CHECK (email LIKE '%_@_%._%'),

    CONSTRAINT ck_utilisateur_hash
        CHECK (CHAR_LENGTH(mot_de_passe) >= 60)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. CATEGORIE
-- ============================================================

CREATE TABLE IF NOT EXISTS categorie (
    id_categorie INT NOT NULL AUTO_INCREMENT,
    nom_categorie VARCHAR(50) NOT NULL,
    description VARCHAR(255) NULL,

    CONSTRAINT pk_categorie PRIMARY KEY (id_categorie),
    CONSTRAINT uq_categorie_nom UNIQUE (nom_categorie)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. FACTEUR_EMISSION
-- valeur is expressed in kg CO2e per unit
-- ============================================================

CREATE TABLE IF NOT EXISTS facteur_emission (
    id_facteur INT NOT NULL AUTO_INCREMENT,
    nom_facteur VARCHAR(100) NOT NULL,
    unite VARCHAR(20) NOT NULL,
    valeur DECIMAL(12,6) NOT NULL,
    source VARCHAR(150) NULL,
    date_mise_a_jour DATE NOT NULL DEFAULT (CURRENT_DATE),
    id_categorie INT NOT NULL,

    CONSTRAINT pk_facteur PRIMARY KEY (id_facteur),
    CONSTRAINT uq_facteur_nom UNIQUE (nom_facteur),

    CONSTRAINT fk_facteur_categorie
        FOREIGN KEY (id_categorie)
        REFERENCES categorie (id_categorie)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_facteur_valeur
        CHECK (valeur >= 0),

    INDEX idx_facteur_categorie (id_categorie)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. ACTIVITE
-- facteur_utilise preserves the historical emission factor
-- ============================================================

CREATE TABLE IF NOT EXISTS activite (
    id_activite INT NOT NULL AUTO_INCREMENT,
    description VARCHAR(255) NOT NULL,
    quantite DECIMAL(12,3) NOT NULL,
    unite VARCHAR(20) NOT NULL,
    date_activite DATE NOT NULL,
    emissions_co2e DECIMAL(14,4) NOT NULL,
    facteur_utilise DECIMAL(12,6) NOT NULL,
    id_utilisateur INT NOT NULL,
    id_categorie INT NOT NULL,
    id_facteur INT NOT NULL,

    CONSTRAINT pk_activite PRIMARY KEY (id_activite),

    CONSTRAINT fk_activite_utilisateur
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_activite_categorie
        FOREIGN KEY (id_categorie)
        REFERENCES categorie (id_categorie)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_activite_facteur
        FOREIGN KEY (id_facteur)
        REFERENCES facteur_emission (id_facteur)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT ck_activite_quantite
        CHECK (quantite > 0),

    CONSTRAINT ck_activite_emissions
        CHECK (emissions_co2e >= 0),

    CONSTRAINT ck_activite_facteur
        CHECK (facteur_utilise >= 0),

    INDEX idx_activite_user_date (id_utilisateur, date_activite),
    INDEX idx_activite_categorie (id_categorie),
    INDEX idx_activite_facteur (id_facteur)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. OBJECTIF
-- valeur_cible represents an emission ceiling in kg CO2e
-- ============================================================

CREATE TABLE IF NOT EXISTS objectif (
    id_objectif INT NOT NULL AUTO_INCREMENT,
    titre VARCHAR(150) NOT NULL,
    valeur_cible DECIMAL(14,4) NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    statut ENUM(
        'EN_COURS',
        'ATTEINT',
        'NON_ATTEINT',
        'ANNULE'
    ) NOT NULL DEFAULT 'EN_COURS',
    id_utilisateur INT NOT NULL,

    CONSTRAINT pk_objectif PRIMARY KEY (id_objectif),

    CONSTRAINT fk_objectif_utilisateur
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_objectif_cible
        CHECK (valeur_cible > 0),

    CONSTRAINT ck_objectif_dates
        CHECK (date_fin >= date_debut),

    INDEX idx_objectif_user_statut (id_utilisateur, statut)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. RAPPORT
-- ============================================================

CREATE TABLE IF NOT EXISTS rapport (
    id_rapport INT NOT NULL AUTO_INCREMENT,
    periode VARCHAR(30) NOT NULL,
    total_emissions DECIMAL(14,4) NOT NULL DEFAULT 0,
    date_generation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_utilisateur INT NOT NULL,

    CONSTRAINT pk_rapport PRIMARY KEY (id_rapport),

    CONSTRAINT fk_rapport_utilisateur
        FOREIGN KEY (id_utilisateur)
        REFERENCES utilisateur (id_utilisateur)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT ck_rapport_total
        CHECK (total_emissions >= 0),

    INDEX idx_rapport_user_date (id_utilisateur, date_generation)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- END OF SCHEMA
-- ============================================================
