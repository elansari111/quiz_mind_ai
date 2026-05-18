package com.quizmindai.dto;

import com.quizmindai.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO pour l'inscription d'un nouvel utilisateur.
 * Le champ role accepte : "ROLE_PROF" ou "ROLE_ETUDIANT"
 */
public class RegisterRequest {

    @NotBlank(message = "Le prénom est requis")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Le nom est requis")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "L'email est requis")
    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est requis")
    @Size(min = 6, message = "Minimum 6 caractères")
    private String password;

    /** Un seul rôle par utilisateur : "ROLE_PROF" ou "ROLE_ETUDIANT" */
    private String role;

    // Getters & Setters
    public String getFirstName()  { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName()   { return lastName; }
    public void setLastName(String lastName)   { this.lastName = lastName; }
    public String getEmail()      { return email; }
    public void setEmail(String email)         { this.email = email; }
    public String getPassword()   { return password; }
    public void setPassword(String password)   { this.password = password; }
    public String getRole()       { return role; }
    public void setRole(String role)           { this.role = role; }
}
