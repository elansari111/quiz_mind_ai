package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.entity.RoleUtilisateur;
import com.quizmindai.evaluation.entity.Utilisateur;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Création simple d'utilisateurs pour le module eval (données de démo / tests). */
@RestController
@RequestMapping("/api/eval/utilisateurs")
public class UtilisateurEvalController {

    private final UtilisateurEvalRepository utilisateurRepository;

    public UtilisateurEvalController(UtilisateurEvalRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @PostMapping
    public ResponseEntity<Utilisateur> create(@RequestBody Map<String, String> body) {
        if (utilisateurRepository.existsByEmail(body.get("email"))) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(body.get("nom"));
        u.setEmail(body.get("email"));
        u.setRole(RoleUtilisateur.valueOf(body.get("role")));
        return ResponseEntity.status(HttpStatus.CREATED).body(utilisateurRepository.save(u));
    }
}
