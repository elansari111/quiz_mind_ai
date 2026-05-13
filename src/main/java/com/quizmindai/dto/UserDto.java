package com.quizmindai.dto;

import com.quizmindai.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

public class UserDto {

    private Long id;

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private Set<Role.RoleName> roles;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private Boolean isActive;

    public UserDto() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private UserDto instance = new UserDto();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder firstName(String firstName) { instance.firstName = firstName; return this; }
        public Builder lastName(String lastName) { instance.lastName = lastName; return this; }
        public Builder email(String email) { instance.email = email; return this; }
        public Builder password(String password) { instance.password = password; return this; }
        public Builder roles(Set<Role.RoleName> roles) { instance.roles = roles; return this; }
        public Builder createdAt(LocalDateTime createdAt) { instance.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { instance.updatedAt = updatedAt; return this; }
        public Builder isActive(Boolean isActive) { instance.isActive = isActive; return this; }
        public UserDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Set<Role.RoleName> getRoles() { return roles; }
    public void setRoles(Set<Role.RoleName> roles) { this.roles = roles; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
