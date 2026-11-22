
-- ============================================================
-- Projet : Suivi d'empreinte carbone
-- Initial reference data
-- MySQL 8.4
-- ============================================================

USE suivi_carbone;

-- ============================================================
-- 1. ROLES
-- ============================================================

INSERT INTO role (id_role, nom_role, description) VALUES
(1, 'ADMIN',
 'Administre utilisateurs, categories et facteurs d''emission'),
(2, 'USER',
 'Enregistre ses activites et suit son empreinte carbone');

-- ============================================================
-- 2. CATEGORIES
-- ============================================================

INSERT INTO categorie (id_categorie, nom_categorie, description) VALUES
(1, 'Transport',
 'Deplacements en voiture, bus, train, avion'),
(2, 'Énergie',
 'Consommation d''electricite et de gaz'),
(3, 'Alimentation',
 'Repas et produits alimentaires');

-- ============================================================
-- 3. EMISSION FACTORS
-- Values are illustrative (kg CO2e per unit).
-- They must be verified against an official source.
-- ============================================================

INSERT INTO facteur_emission
(id_facteur, nom_facteur, unite, valeur, source,
 date_mise_a_jour, id_categorie)
VALUES
(1, 'Voiture essence', 'km', 0.192000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 1),

(2, 'Bus urbain', 'km', 0.103000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 1),

(3, 'Train regional', 'km', 0.024000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 1),

(4, 'Avion court-courrier', 'km', 0.258000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 1),

(5, 'Electricite (reseau)', 'kWh', 0.052000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 2),

(6, 'Gaz naturel', 'kWh', 0.227000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 2),

(7, 'Viande de boeuf', 'kg', 27.000000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 3),

(8, 'Poulet', 'kg', 6.900000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 3),

(9, 'Legumes de saison', 'kg', 0.500000,
 'Valeur illustrative (type ADEME)', '2026-09-01', 3);

-- ============================================================
-- END OF INITIAL REFERENCE DATA
-- ============================================================
