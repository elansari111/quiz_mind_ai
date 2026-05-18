package com.quizmindai.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;

import java.util.Set;

/**
 * Entité Role.
 * Rôles supportés : ROLE_PROF et ROLE_ETUDIANT.
 * getAuthority() retourne directement le nom du rôle (ex: "ROLE_PROF").
 */
@Entity
@Table(name = "roles")
public class Role implements GrantedAuthority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    @Enumerated(EnumType.STRING)
    private RoleName name;

    @ManyToMany(mappedBy = "roles")
    private Set<User> users;

    public Role() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Role instance = new Role();
        public Builder id(Long id)         { instance.id = id; return this; }
        public Builder name(RoleName name) { instance.name = name; return this; }
        public Role build()                { return instance; }
    }

    public Long getId()      { return id; }
    public void setId(Long id) { this.id = id; }
    public RoleName getName()  { return name; }
    public void setName(RoleName name) { this.name = name; }
    public Set<User> getUsers() { return users; }
    public void setUsers(Set<User> users) { this.users = users; }

    @Override
    public String getAuthority() {
        return name.name(); // Ex: "ROLE_PROF"
    }

    public enum RoleName {
        ROLE_PROF,
        ROLE_ETUDIANT
    }
}
