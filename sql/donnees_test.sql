-- ============================================================
-- TP 10 - Script de donnees de test pour le Systeme de Gestion
-- Academique Supdeco Dakar.
--
-- Ce script suppose que la base supdeco_db et les tables filieres/
-- etudiants/cours/inscriptions existent deja (creees aux TP precedents,
-- ou automatiquement par Hibernate au premier lancement de l'application
-- grace a spring.jpa.hibernate.ddl-auto=update).
--
-- Il ajoute simplement des donnees de demonstration coherentes pour
-- pouvoir tester rapidement toutes les fonctionnalites (CRUD, notes,
-- moyennes) sans tout ressaisir a la main.
-- ============================================================

USE supdeco_db;

-- ------------------------------------------------------------
-- Filieres (si absentes)
-- ------------------------------------------------------------
INSERT INTO filieres (code, nom_filiere)
SELECT * FROM (SELECT 'GL' AS code, 'Génie Logiciel' AS nom_filiere) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM filieres WHERE code = 'GL');

INSERT INTO filieres (code, nom_filiere)
SELECT * FROM (SELECT 'RT' AS code, 'Réseaux et Télécoms' AS nom_filiere) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM filieres WHERE code = 'RT');

INSERT INTO filieres (code, nom_filiere)
SELECT * FROM (SELECT 'IA' AS code, 'Intelligence Artificielle' AS nom_filiere) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM filieres WHERE code = 'IA');

-- Corrige les accents si les filieres ont deja ete inserees sans accents
UPDATE filieres SET nom_filiere = 'Génie Logiciel' WHERE code = 'GL';
UPDATE filieres SET nom_filiere = 'Réseaux et Télécoms' WHERE code = 'RT';
UPDATE filieres SET nom_filiere = 'Intelligence Artificielle' WHERE code = 'IA';

-- ------------------------------------------------------------
-- Cours
-- ------------------------------------------------------------
INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'JEE301' AS code, 'Technologie JEE' AS intitule, 4 AS credits, 'Mr Gueye' AS enseignant) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'JEE301');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'BDD201' AS code, 'Base de Données Avancées' AS intitule, 4 AS credits, 'Dr Faye' AS enseignant) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'BDD201');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'IA401' AS code, 'IA Avancées' AS intitule, 4 AS credits, 'Mr NToutoume' AS enseignant) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'IA401');

-- Cours supplementaires
INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'TLA220' AS code, 'Théorie des langages' AS intitule, 3 AS credits, 'Mr Diallo' AS enseignant) AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'TLA220');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'TGR230', 'Théorie des graphes', 3, 'Mr Mbaye') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'TGR230');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'AD350', 'Analyse de Données', 3, 'Mr Cisse') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'AD350');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'ANG105', 'Anglais 5 & Préparation au TOEFL', 2, 'Mr Zion') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'ANG105');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'JSK320', 'Java Socket', 3, 'Mr Sy') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'JSK320');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'GP400', 'Gestion de Projet', 2, 'Mr Niang') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'GP400');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'DVO340', 'DevOps', 3, 'Mr Ndiaye') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'DVO340');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'TST360', 'Test Logiciel', 3, 'Mr Ndiaye') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'TST360');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'ARC305', 'Architecture Logiciel', 4, 'Mr Ndiaye') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'ARC305');

INSERT INTO cours (code, intitule, credits, enseignant)
SELECT * FROM (SELECT 'DRN270', 'Droit Numérique', 2, 'Mme Noelaki') AS t
WHERE NOT EXISTS (SELECT 1 FROM cours WHERE code = 'DRN270');

-- Corrige les accents si les cours ont deja ete inseres sans accents
UPDATE cours SET intitule = 'Base de Données Avancées' WHERE code = 'BDD201';
UPDATE cours SET intitule = 'IA Avancées' WHERE code = 'IA401';
UPDATE cours SET intitule = 'Théorie des langages' WHERE code = 'TLA220';
UPDATE cours SET intitule = 'Théorie des graphes' WHERE code = 'TGR230';
UPDATE cours SET intitule = 'Analyse de Données' WHERE code = 'AD350';
UPDATE cours SET intitule = 'Anglais 5 & Préparation au TOEFL' WHERE code = 'ANG105';
UPDATE cours SET intitule = 'Droit Numérique' WHERE code = 'DRN270';

-- ------------------------------------------------------------
-- Etudiants de demonstration (matricules prefixes FINAL pour eviter
-- tout conflit avec les etudiants deja crees aux TP precedents)
-- ------------------------------------------------------------
INSERT INTO etudiants (matricule, nom, prenom, email, filiere_id)
SELECT 'FINAL001', 'Ba', 'Khadija', 'khadija.ba@supdeco.sn', id FROM filieres WHERE code = 'GL'
UNION ALL
SELECT 'FINAL002', 'Diouf', 'Malick', 'malick.diouf@supdeco.sn', id FROM filieres WHERE code = 'RT'
UNION ALL
SELECT 'FINAL003', 'Kane', 'Ndeye', 'ndeye.kane@supdeco.sn', id FROM filieres WHERE code = 'IA'
ON DUPLICATE KEY UPDATE matricule = matricule;

-- ------------------------------------------------------------
-- Utilisateurs de connexion (ADMIN / ENSEIGNANT)
-- ------------------------------------------------------------
-- Remarque : ce script SQL ne cree PAS les comptes utilisateurs, car
-- leur mot de passe doit etre encode en BCrypt (impossible a ecrire en
-- clair dans un script SQL). Les comptes de test sont crees
-- automatiquement au demarrage de l'application par
-- sn.supdeco.tp10.config.InitialisationDonnees :
--   - admin / admin123  (role ADMIN)
--   - prof  / prof123   (role ENSEIGNANT)
