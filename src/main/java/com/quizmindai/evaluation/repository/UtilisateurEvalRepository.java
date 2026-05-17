package com.quizmindai.evaluation.repository;

import com.quizmindai.evaluation.entity.RoleUtilisateur;
import com.quizmindai.evaluation.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurEvalRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByIdAndRole(Long id, RoleUtilisateur role);

    List<Utilisateur> findByRole(RoleUtilisateur role);
}
