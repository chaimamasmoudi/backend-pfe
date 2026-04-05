-- =============================================================================
-- GMAO SFAX SILVER STAR — SCRIPT POSTGRESQL (ÉTUDIANT 1 — ATELIER / CHAIMA)
-- -----------------------------------------------------------------------------
-- Même logique que le script "base_commune_gmao.sql" d'Ahmed : nettoyage, DDL,
-- données de démo. Ici : uniquement TES tables + tables communes + minimum ERP
-- (fournisseur, piece_detachee) pour la clé étrangère intervention_piece → pièce.
-- -----------------------------------------------------------------------------
-- Tables gérées par Chaima (répartition) :
--   vehicule, intervention, intervention_piece, planification, rapport,
--   notification, technicien
-- Tables communes incluses ici :
--   role, permission, role_permission, utilisateur, admins
-- Tables ERP minimales (référence pièces — détail côté Ahmed) :
--   fournisseur, piece_detachee
-- -----------------------------------------------------------------------------
-- Exécution :
--   1) Créer la base : CREATE DATABASE "Gmao_sfax_silver_star" ENCODING 'UTF8';
--      (Query Tool connecté à la base "postgres")
--   2) Ouvrir Query Tool sur "Gmao_sfax_silver_star", coller ce fichier, F5.
--   Ou : psql -U postgres -d Gmao_sfax_silver_star -f base_atelier_chaima.sql
-- -----------------------------------------------------------------------------
-- Mot de passe des comptes de démo : password123
-- =============================================================================

-- ─── 1. Nettoyage (supprime l’ancienne structure si présente — périmètre script) ─
DROP TABLE IF EXISTS role_permission CASCADE;
DROP TABLE IF EXISTS intervention_piece CASCADE;
DROP TABLE IF EXISTS rapport CASCADE;
DROP TABLE IF EXISTS planification CASCADE;
DROP TABLE IF EXISTS notification CASCADE;
DROP TABLE IF EXISTS intervention CASCADE;
DROP TABLE IF EXISTS vehicule CASCADE;
DROP TABLE IF EXISTS technicien CASCADE;
DROP TABLE IF EXISTS piece_detachee CASCADE;
DROP TABLE IF EXISTS fournisseur CASCADE;
DROP TABLE IF EXISTS utilisateur CASCADE;
DROP TABLE IF EXISTS permission CASCADE;
DROP TABLE IF EXISTS role CASCADE;
DROP TABLE IF EXISTS admins CASCADE;

-- ─── 2. Schéma — Sécurité & utilisateurs (commun — aligné sur le script Ahmed) ─

CREATE TABLE role (
    id                      BIGSERIAL PRIMARY KEY,
    libelle                 VARCHAR(255) NOT NULL UNIQUE,
    description             VARCHAR(500),
    niveau_hierarchique     INTEGER NOT NULL
);

CREATE TABLE permission (
    id       BIGSERIAL PRIMARY KEY,
    module   VARCHAR(255) NOT NULL,
    action   VARCHAR(255) NOT NULL
);

CREATE TABLE role_permission (
    role_id       BIGINT NOT NULL REFERENCES role (id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permission (id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE utilisateur (
    id                   BIGSERIAL PRIMARY KEY,
    nom                  VARCHAR(255) NOT NULL,
    prenom               VARCHAR(255) NOT NULL,
    email                VARCHAR(255) NOT NULL UNIQUE,
    mot_de_passe         VARCHAR(255) NOT NULL,
    telephone            VARCHAR(255),
    photo_url            VARCHAR(255),
    poste                VARCHAR(255),
    specialite           VARCHAR(255),
    service              VARCHAR(255),
    role_id              BIGINT NOT NULL REFERENCES role (id),
    statut               VARCHAR(255) NOT NULL,
    langue               VARCHAR(255),
    notifications_email  BOOLEAN NOT NULL DEFAULT TRUE,
    actif                BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation        TIMESTAMP
);

-- Compte technique back-office JWT (module auth existant)
CREATE TABLE admins (
    id                        BIGSERIAL PRIMARY KEY,
    firstname                 VARCHAR(255),
    lastname                  VARCHAR(255),
    email                     VARCHAR(255) NOT NULL UNIQUE,
    password                  VARCHAR(255),
    active                    BOOLEAN NOT NULL DEFAULT TRUE,
    role                      VARCHAR(255) DEFAULT 'ADMIN',
    verification_code         VARCHAR(255),
    verification_expire_at    TIMESTAMP,
    temp_password             VARCHAR(255),
    temp_password_expire_at   TIMESTAMP,
    created_at                TIMESTAMP,
    updated_at                TIMESTAMP
);

-- ─── 3. Schéma — ERP minimal (pièces / fournisseurs — FK pour intervention_piece) ─

CREATE TABLE fournisseur (
    id         BIGSERIAL PRIMARY KEY,
    nom        VARCHAR(255) NOT NULL,
    contact    VARCHAR(255),
    telephone  VARCHAR(255),
    email      VARCHAR(255),
    adresse    VARCHAR(255),
    actif      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE piece_detachee (
    id                  BIGSERIAL PRIMARY KEY,
    nom                 VARCHAR(255) NOT NULL,
    reference           VARCHAR(255) NOT NULL UNIQUE,
    categorie           VARCHAR(255),
    quantite_magasin    INTEGER,
    quantite_atelier    INTEGER,
    seuil_alerte        INTEGER,
    prix_achat          NUMERIC(10,3),
    prix_vente          NUMERIC(10,3),
    fournisseurid       BIGINT REFERENCES fournisseur (id),
    datedernieremaj     TIMESTAMP
);

-- ─── 4. Schéma — Atelier (Chaima : véhicule, intervention, pièces, planning…) ───

CREATE TABLE technicien (
    id               BIGSERIAL PRIMARY KEY,
    utilisateur_id   BIGINT NOT NULL UNIQUE REFERENCES utilisateur (id) ON DELETE CASCADE,
    specialite       VARCHAR(255),
    disponible       BOOLEAN NOT NULL DEFAULT TRUE,
    telephone        VARCHAR(255),
    date_creation    TIMESTAMP
);

CREATE TABLE vehicule (
    id                              BIGSERIAL PRIMARY KEY,
    vin                             VARCHAR(255) NOT NULL UNIQUE,
    immatriculation                 VARCHAR(255) NOT NULL UNIQUE,
    marque                          VARCHAR(255) NOT NULL,
    modele                          VARCHAR(255) NOT NULL,
    annee                           INTEGER,
    kilometrage                     INTEGER,
    proprietaire_id                 BIGINT NOT NULL REFERENCES utilisateur (id),
    date_prochain_entretien         DATE,
    kilometrage_prochain_entretien  INTEGER,
    date_ajout                      TIMESTAMP
);

CREATE TABLE intervention (
    id                      BIGSERIAL PRIMARY KEY,
    type_interv             VARCHAR(255) NOT NULL,
    description             VARCHAR(255),
    date_debut              TIMESTAMP NOT NULL,
    date_fin                TIMESTAMP,
    statut                  VARCHAR(255) NOT NULL,
    date_estimee            TIMESTAMP,
    duree_estimee_heures    INTEGER,
    rapport_technique       VARCHAR(5000),
    vehicule_id             BIGINT NOT NULL REFERENCES vehicule (id),
    technicien_id           BIGINT REFERENCES technicien (id),
    cree_par                BIGINT NOT NULL REFERENCES utilisateur (id),
    cout_total              NUMERIC(10,3),
    observations            TEXT,
    date_creation           TIMESTAMP
);

CREATE TABLE intervention_piece (
    id                 BIGSERIAL PRIMARY KEY,
    intervention_id    BIGINT NOT NULL REFERENCES intervention (id) ON DELETE CASCADE,
    piece_id           BIGINT NOT NULL,
    quantite_utilisee  INTEGER NOT NULL,
    prix_applique      NUMERIC(10,3)
);

ALTER TABLE intervention_piece
    ADD CONSTRAINT intervention_piece_piece_id_fkey
    FOREIGN KEY (piece_id) REFERENCES piece_detachee (id);

CREATE TABLE rapport (
    id               BIGSERIAL PRIMARY KEY,
    contenu          TEXT,
    date_creation    TIMESTAMP,
    intervention_id  BIGINT REFERENCES intervention (id),
    redige_par_id    BIGINT REFERENCES utilisateur (id)
);

CREATE TABLE planification (
    id               BIGSERIAL PRIMARY KEY,
    date_rdv         DATE NOT NULL,
    heure_rdv        TIME NOT NULL,
    type_rdv         VARCHAR(255) NOT NULL,
    statut           VARCHAR(255),
    vehicule_id      BIGINT NOT NULL REFERENCES vehicule (id),
    technicien_id    BIGINT REFERENCES technicien (id),
    intervention_id  BIGINT REFERENCES intervention (id),
    notes            VARCHAR(255),
    date_creation    TIMESTAMP
);

CREATE TABLE notification (
    id            BIGSERIAL PRIMARY KEY,
    message       TEXT NOT NULL,
    dateenvoi     TIMESTAMP,
    lue           BOOLEAN NOT NULL DEFAULT FALSE,
    typenotif     VARCHAR(255) NOT NULL,
    utilisateurid BIGINT NOT NULL REFERENCES utilisateur (id)
);

CREATE INDEX IF NOT EXISTS idx_intervention_vehicule ON intervention (vehicule_id);
CREATE INDEX IF NOT EXISTS idx_intervention_technicien ON intervention (technicien_id);
CREATE INDEX IF NOT EXISTS idx_intervention_statut ON intervention (statut);
CREATE INDEX IF NOT EXISTS idx_planification_date ON planification (date_rdv);
CREATE INDEX IF NOT EXISTS idx_notification_user ON notification (utilisateurid);

-- ─── 5. Données de démonstration (même esprit que le script Ahmed / base commune) ─

INSERT INTO role (id, libelle, description, niveau_hierarchique) VALUES
(1, 'ROLE_ADMIN', 'Administrateur complet du système', 1),
(2, 'ROLE_RESPONSABLE', 'Responsable d''atelier ou magasin', 2),
(3, 'ROLE_TECHNICIEN', 'Technicien de maintenance', 3),
(4, 'ROLE_RECEPTIONNAIRE', 'Réceptionnaire client', 4),
(5, 'ROLE_CLIENT', 'Client externe propriétaire de véhicule', 5),
(6, 'ROLE_CHEF_ATELIER', 'Chef d''atelier — validation rapports / statuts', 2),
(7, 'ROLE_CONSEILLER_SERVICE', 'Conseiller service — suivi client / interface atelier', 4),
(8, 'ROLE_DIRECTEUR_TECHNIQUE', 'Directeur technique — pilotage transverse', 1);
SELECT setval(pg_get_serial_sequence('role', 'id'), (SELECT MAX(id) FROM role));

INSERT INTO permission (id, module, action) VALUES
(1, 'STOCK', 'VOIR'), (2, 'STOCK', 'AJOUTER'), (3, 'STOCK', 'SORTIR'),
(4, 'INTERVENTION', 'CREER'), (5, 'INTERVENTION', 'MODIFIER'), (6, 'INTERVENTION', 'CLOTURER'),
(7, 'UTILISATEUR', 'GERER'), (8, 'KPI', 'VOIR_DASHBOARD');
SELECT setval(pg_get_serial_sequence('permission', 'id'), (SELECT MAX(id) FROM permission));

INSERT INTO role_permission (role_id, permission_id) SELECT 1, id FROM permission;

-- BCrypt : password123
INSERT INTO utilisateur (id, nom, prenom, email, mot_de_passe, role_id, statut, langue, notifications_email, actif, date_creation) VALUES
(1, 'Sfar', 'Hedi', 'admin@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 1, 'ACTIF', 'fr', true, true, NOW()),
(2, 'Trabelsi', 'Ahmet', 'responsable@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 2, 'ACTIF', 'fr', true, true, NOW()),
(3, 'Jalloul', 'Anis', 'anis.j@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 3, 'ACTIF', 'fr', true, true, NOW()),
(4, 'Bouaziz', 'Mohamed', 'm.bouaziz@gmail.com', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 5, 'ACTIF', 'fr', true, true, NOW()),
(5, 'Mansour', 'Karim', 'chef.atelier@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 6, 'ACTIF', 'fr', true, true, NOW()),
(6, 'Gharbi', 'Sonia', 'conseiller@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', 7, 'ACTIF', 'fr', true, true, NOW());
SELECT setval(pg_get_serial_sequence('utilisateur', 'id'), (SELECT MAX(id) FROM utilisateur));

INSERT INTO admins (firstname, lastname, email, password, active, role, created_at) VALUES
('Hedi', 'Sfar', 'admin@silverstar.tn', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00dmRe.26bcSgu', true, 'ADMIN', NOW());

INSERT INTO technicien (id, utilisateur_id, specialite, disponible, date_creation) VALUES
(1, 3, 'Moteur Diesel & Electronique', true, NOW());
SELECT setval(pg_get_serial_sequence('technicien', 'id'), (SELECT MAX(id) FROM technicien));

INSERT INTO fournisseur (id, nom, contact, telephone, email, adresse, actif) VALUES
(1, 'Tunisie Auto Parts', 'Mr. Mahmoud', '74123456', 'contact@tap.tn', 'Route de Tunis km 5, Sfax', true),
(2, 'Bosch Service Sfax', 'Mr. Farhat', '74667788', 'service@bosch-sfax.com', 'Avenue Majida Boulila', true);
SELECT setval(pg_get_serial_sequence('fournisseur', 'id'), (SELECT MAX(id) FROM fournisseur));

INSERT INTO piece_detachee (id, nom, reference, categorie, quantite_magasin, quantite_atelier, seuil_alerte, prix_achat, prix_vente, fournisseurid, datedernieremaj) VALUES
(1, 'Filtre à Huile Mercedes', 'FIL-HU-MB01', 'FILTRES', 50, 5, 10, 25.000, 45.000, 1, NOW()),
(2, 'Plaquettes de frein Avant', 'BRK-AV-01', 'FREINAGE', 2, 0, 5, 85.000, 120.000, 2, NOW()),
(3, 'Huile 5W40 1L', 'OIL-5W40-1L', 'LUBRIFIANTS', 100, 20, 20, 12.500, 22.000, 1, NOW());
SELECT setval(pg_get_serial_sequence('piece_detachee', 'id'), (SELECT MAX(id) FROM piece_detachee));

INSERT INTO vehicule (id, vin, immatriculation, marque, modele, annee, kilometrage, proprietaire_id, date_prochain_entretien, kilometrage_prochain_entretien, date_ajout) VALUES
(1, 'VMB2024ACTROS01', '224 TUN 5000', 'Mercedes', 'Actros 1844', 2021, 150000, 4, '2024-12-01', 165000, NOW()),
(2, 'VMB2022SPRINT02', '210 TUN 1234', 'Mercedes', 'Sprinter', 2019, 280000, 4, '2024-06-15', 290000, NOW());
SELECT setval(pg_get_serial_sequence('vehicule', 'id'), (SELECT MAX(id) FROM vehicule));

INSERT INTO intervention (id, type_interv, description, date_debut, date_fin, statut, date_estimee, duree_estimee_heures, rapport_technique, vehicule_id, technicien_id, cree_par, cout_total, observations, date_creation) VALUES
(1, 'MAINTENANCE', 'Vidange moteur + Changement filtres', NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 day', 'TERMINE', NOW(), 4, 'Vidange effectuée avec succès. Filtre huile changé.', 1, 1, 1, 150.000, 'Rien à signaler', NOW()),
(2, 'REPARATION', 'Changement plaquettes de frein', NOW(), NULL, 'EN_COURS', NOW() + INTERVAL '4 hours', 2, NULL, 2, 1, 1, 0, 'Sifflement au freinage', NOW());
SELECT setval(pg_get_serial_sequence('intervention', 'id'), (SELECT MAX(id) FROM intervention));

INSERT INTO intervention_piece (id, intervention_id, piece_id, quantite_utilisee, prix_applique) VALUES
(1, 1, 1, 1, 45.000),
(2, 1, 3, 7, 22.000);
SELECT setval(pg_get_serial_sequence('intervention_piece', 'id'), (SELECT MAX(id) FROM intervention_piece));

INSERT INTO notification (id, message, dateenvoi, lue, typenotif, utilisateurid) VALUES
(1, 'Stock critique : Plaquettes de frein Avant (Réf: BRK-AV-01). Quantité : 2', NOW(), false, 'ALERTE_STOCK', 1),
(2, 'Rappel entretien pour Mercedes Actros (224 TUN 5000) dans 15 jours.', NOW(), false, 'RAPPEL_ENTRETIEN', 1);
SELECT setval(pg_get_serial_sequence('notification', 'id'), (SELECT MAX(id) FROM notification));

INSERT INTO planification (id, date_rdv, heure_rdv, type_rdv, statut, vehicule_id, technicien_id, intervention_id, notes, date_creation) VALUES
(1, CURRENT_DATE + 5, '10:00:00', 'ENTRETIEN_PERIODIQUE', 'PLANIFIE', 1, 1, NULL, 'Révision complète', NOW());
SELECT setval(pg_get_serial_sequence('planification', 'id'), (SELECT MAX(id) FROM planification));

INSERT INTO rapport (id, contenu, date_creation, intervention_id, redige_par_id) VALUES
(1, 'Vidange et filtres OK. Contrôle niveaux : normal.', NOW() - INTERVAL '1 day', 1, 3);
SELECT setval(pg_get_serial_sequence('rapport', 'id'), (SELECT MAX(id) FROM rapport));

-- =============================================================================
SELECT 'GMAO SFAX SILVER STAR — Script atelier Chaima exécuté avec succès.' AS message;
