package com.quizmindai.dto;

import java.util.List;

/**
 * DTO retourné après login réussi.
 * Contient le JWT + infos utilisateur pour le frontend.
 */
public class AuthResponse {

    private String token;
    private String type = "Bearer";
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private List<String> roles;   // Ex: ["ROLE_PROF"]

    public AuthResponse() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private AuthResponse r = new AuthResponse();
        public Builder token(String t)          { r.token = t; return this; }
        public Builder userId(Long id)          { r.userId = id; return this; }
        public Builder email(String e)          { r.email = e; return this; }
        public Builder firstName(String f)      { r.firstName = f; return this; }
        public Builder lastName(String l)       { r.lastName = l; return this; }
        public Builder roles(List<String> roles){ r.roles = roles; return this; }
        public AuthResponse build()             { return r; }
    }

    public String getToken()      { return token; }
    public String getType()       { return type; }
    public Long getUserId()       { return userId; }
    public String getEmail()      { return email; }
    public String getFirstName()  { return firstName; }
    public String getLastName()   { return lastName; }
    public List<String> getRoles(){ return roles; }
}
