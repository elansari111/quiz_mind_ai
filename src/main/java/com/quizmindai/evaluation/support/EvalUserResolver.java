package com.quizmindai.evaluation.support;

import com.quizmindai.entity.User;
import com.quizmindai.evaluation.entity.RoleUtilisateur;
import com.quizmindai.evaluation.entity.Utilisateur;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import com.quizmindai.exception.UnauthorizedAccessException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class EvalUserResolver {

    private final UtilisateurEvalRepository utilisateurEvalRepository;

    public EvalUserResolver(UtilisateurEvalRepository utilisateurEvalRepository) {
        this.utilisateurEvalRepository = utilisateurEvalRepository;
    }

    public Long resolveStudentId(UserDetails currentUser) {
        requireRole(currentUser, "ROLE_ETUDIANT");
        return resolveByEmail(currentUser, RoleUtilisateur.ETUDIANT, "étudiant");
    }

    public Long resolveProfId(UserDetails currentUser) {
        requireRole(currentUser, "ROLE_PROF");
        return resolveByEmail(currentUser, RoleUtilisateur.PROF, "professeur");
    }

    private void requireRole(UserDetails currentUser, String role) {
        if (currentUser == null) {
            throw new UnauthorizedAccessException("Authentification requise");
        }
        boolean ok = currentUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role::equals);
        if (!ok) {
            throw new UnauthorizedAccessException("Rôle " + role + " requis");
        }
    }

    private Long resolveByEmail(UserDetails currentUser, RoleUtilisateur expectedRole, String roleLabel) {
        if (currentUser instanceof User user) {
            Utilisateur evalUser = utilisateurEvalRepository.findByEmail(user.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Aucun utilisateur d'évaluation pour cet email. "
                                    + "Créez-le via POST /api/eval/utilisateurs"));
            if (evalUser.getRole() != expectedRole) {
                throw new IllegalArgumentException("Le compte d'évaluation n'est pas un " + roleLabel);
            }
            return evalUser.getId();
        }
        throw new IllegalArgumentException("JWT invalide");
    }
}
