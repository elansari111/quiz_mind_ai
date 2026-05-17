package com.quizmindai.config;

import com.quizmindai.entity.Role;
import com.quizmindai.entity.Role.RoleName;
import com.quizmindai.entity.User;
import com.quizmindai.repository.RoleRepository;
import com.quizmindai.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Garantit les comptes démo au démarrage (mots de passe BCrypt + rôles).
 * Corrige aussi la colonne roles.name si l'ancien schéma MySQL est trop courte.
 */
@Component
public class DemoAccountInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoAccountInitializer.class);

    private final JdbcTemplate jdbcTemplate;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoAccountInitializer(JdbcTemplate jdbcTemplate,
                                  RoleRepository roleRepository,
                                  UserRepository userRepository,
                                  PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        widenRolesNameColumn();
        fixQuestionsTableSchema();

        Role profRole = ensureRole(RoleName.ROLE_PROF);
        Role etudiantRole = ensureRole(RoleName.ROLE_ETUDIANT);

        seedDemoUser("prof@quizmindai.com", "Jean", "Dupont", "prof123", profRole);
        seedDemoUser("etudiant@quizmindai.com", "Marie", "Martin", "etudiant123", etudiantRole);

        log.info("Comptes démo prêts : prof@quizmindai.com / prof123, etudiant@quizmindai.com / etudiant123");
    }

    private void widenRolesNameColumn() {
        try {
            jdbcTemplate.execute("ALTER TABLE roles MODIFY COLUMN name VARCHAR(50) NOT NULL");
        } catch (Exception e) {
            log.debug("ALTER roles.name ignoré (déjà OK) : {}", e.getMessage());
        }
    }

    private void fixQuestionsTableSchema() {
        try {
            // Table questions
            jdbcTemplate.execute("ALTER TABLE questions MODIFY COLUMN quiz_id BIGINT NULL");
            jdbcTemplate.execute("ALTER TABLE questions MODIFY COLUMN exam_id BIGINT NULL");
            
            // Table submissions
            jdbcTemplate.execute("ALTER TABLE submissions MODIFY COLUMN quiz_id BIGINT NULL");
            jdbcTemplate.execute("ALTER TABLE submissions MODIFY COLUMN exam_id BIGINT NULL");
            
            log.info("Colonnes quiz_id et exam_id des tables questions et submissions passées en NULLABLE.");
        } catch (Exception e) {
            log.debug("ALTER tables ignoré (déjà OK) : {}", e.getMessage());
        }
    }

    private Role ensureRole(RoleName name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(Role.builder().name(name).build()));
    }

    private void seedDemoUser(String email, String firstName, String lastName,
                              String rawPassword, Role role) {
        String encoded = passwordEncoder.encode(rawPassword);

        userRepository.findByEmail(email).ifPresentOrElse(user -> {
            user.setPassword(encoded);
            user.setIsActive(true);
            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                Set<Role> roles = new HashSet<>();
                roles.add(role);
                user.setRoles(roles);
            }
            userRepository.save(user);
        }, () -> {
            Set<Role> roles = new HashSet<>();
            roles.add(role);
            User user = User.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .email(email)
                    .password(encoded)
                    .isActive(true)
                    .roles(roles)
                    .build();
            userRepository.save(user);
        });
    }
}
