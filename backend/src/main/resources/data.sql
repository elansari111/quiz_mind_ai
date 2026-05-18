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
 NOW(), NOW(), true),
(6, 'Lucas', 'Dubois', 'etudiant2@quizmindai.com',
 '$2a$10$TlzGCNAFMhCxb.fGKsepV.0pV2kGGjW.pJ.gAYxf/jJ2Kz8I7pF3W',
 NOW(), NOW(), true);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (2, 2), (6, 2);

-- ─── Comptes démo module eval (password: password) ─────────────
INSERT IGNORE INTO users (id, first_name, last_name, email, password, created_at, updated_at, is_active) VALUES
(3, 'Paul', 'Professeur', 'prof@quizmind.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
 NOW(), NOW(), true),
(4, 'Alice', 'Durand', 'etudiant1@quizmind.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
 NOW(), NOW(), true),
(5, 'Bob', 'Bernard', 'etudiant2@quizmind.com',
 '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
 NOW(), NOW(), true);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (3, 1), (4, 2), (5, 2);

-- ─── Module évaluation (tables eval_*) ─────────────────────────
INSERT IGNORE INTO eval_utilisateurs (id, nom, email, role) VALUES
(1, 'Paul Professeur', 'prof@quizmind.com', 'PROF'),
(2, 'Alice Durand', 'etudiant1@quizmind.com', 'ETUDIANT'),
(3, 'Bob Bernard', 'etudiant2@quizmind.com', 'ETUDIANT');

INSERT IGNORE INTO eval_quizzes (id, titre, description, duree_minutes, date_creation, date_debut, actif, professeur_id) VALUES
(1, 'Quiz Java — POO',
 'Évaluation sur les bases de la programmation orientée objet en Java.',
 30, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 2 HOUR), true, 1);

INSERT IGNORE INTO eval_questions (id, texte, type, options, reponse_correcte, points, quiz_id) VALUES
(1, 'Quel mot-clé définit une classe en Java ?', 'QCM',
 'class|interface|struct|module', 'class', 2, 1),
(2, 'Sélectionnez les principes de la POO (plusieurs réponses).', 'CHOIX_MULTIPLE',
 'Encapsulation|Héritage|Polymorphisme|Compilation', 'Encapsulation|Héritage|Polymorphisme', 3, 1),
(3, 'Java est un langage orienté objet.', 'VRAI_FAUX',
 'Vrai|Faux', 'Vrai', 1, 1);

-- Tentative expirée (deadline dépassée) pour etudiant2
INSERT IGNORE INTO eval_tentatives_quiz (id, etudiant_id, quiz_id, date_debut, date_fin, statut, score, tab_session_id) VALUES
(1, 3, 1, DATE_SUB(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 'EXPIRE', 0, 'demo-expired-session');
