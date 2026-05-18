package com.quizmindai.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Composant de self-healing de la base de données.
 * Détecte et supprime automatiquement les contraintes CHECK restrictives
 * sur la table 'exams' pour permettre la sauvegarde du statut 'LOBBY'.
 */
@Component
public class DatabaseSelfHealingConfig implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseSelfHealingConfig(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // Force la colonne 'statut' à être un VARCHAR standard pour accepter n'importe quelle valeur de l'enum Java
            jdbcTemplate.execute("ALTER TABLE exams MODIFY COLUMN statut VARCHAR(255)");
            System.out.println("[DatabaseSelfHealing] Colonne 'statut' de la table 'exams' convertie avec succès en VARCHAR(255).");

            // Optionnel : essayer de supprimer les contraintes CHECK au cas où elles existent toujours
            List<String> constraints = jdbcTemplate.queryForList(
                "SELECT CONSTRAINT_NAME FROM information_schema.TABLE_CONSTRAINTS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'exams' AND CONSTRAINT_TYPE = 'CHECK'",
                String.class
            );

            if (constraints != null && !constraints.isEmpty()) {
                for (String constraint : constraints) {
                    try {
                        jdbcTemplate.execute("ALTER TABLE exams DROP CHECK " + constraint);
                        System.out.println("[DatabaseSelfHealing] Supprimé la contrainte CHECK : " + constraint);
                    } catch (Exception e) {
                        // Ignorer
                    }
                }
            }

            // Gagner du temps : insérer programmatiquement etudiant2 s'il n'existe pas
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE email = 'etudiant2@quizmindai.com'", Integer.class);
            if (count == null || count == 0) {
                // Insérer l'étudiant 2 avec l'ID 6
                jdbcTemplate.execute(
                    "INSERT INTO users (id, first_name, last_name, email, password, created_at, updated_at, is_active) " +
                    "VALUES (6, 'Lucas', 'Dubois', 'etudiant2@quizmindai.com', '$2a$10$TlzGCNAFMhCxb.fGKsepV.0pV2kGGjW.pJ.gAYxf/jJ2Kz8I7pF3W', NOW(), NOW(), true)"
                );
                // Lier au rôle ROLE_ETUDIANT (id 2)
                jdbcTemplate.execute("INSERT INTO user_roles (user_id, role_id) VALUES (6, 2)");
                System.out.println("[DatabaseSelfHealing] Étudiant 2 (Lucas Dubois) créé programmatiquement avec succès !");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseSelfHealing] Note : Impossible d'altérer la table ou d'insérer l'étudiant. Détail : " + e.getMessage());
        }
    }
}
