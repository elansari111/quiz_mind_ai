-- ═══════════════════════════════════════════════════════════════
-- Données initiales pour Quiz Mind AI
-- Rôles : ROLE_PROF et ROLE_ETUDIANT
-- ═══════════════════════════════════════════════════════════════

-- Roles
INSERT IGNORE INTO roles (id, name) VALUES
(1, 'ROLE_PROF'),
(2, 'ROLE_ETUDIANT');

-- ─── Professeur (password: prof123) ───────────────────────────
INSERT IGNORE INTO users (id, first_name, last_name, email, password, created_at, updated_at, is_active) VALUES
(1, 'Jean', 'Dupont', 'prof@quizmindai.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LnkluYKqBrm',
 NOW(), NOW(), true);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (1, 1);

-- ─── Étudiant (password: etudiant123) ─────────────────────────
INSERT IGNORE INTO users (id, first_name, last_name, email, password, created_at, updated_at, is_active) VALUES
(2, 'Marie', 'Martin', 'etudiant@quizmindai.com',
 '$2a$10$TlzGCNAFMhCxb.fGKsepV.0pV2kGGjW.pJ.gAYxf/jJ2Kz8I7pF3W',
 NOW(), NOW(), true);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (2, 2);
