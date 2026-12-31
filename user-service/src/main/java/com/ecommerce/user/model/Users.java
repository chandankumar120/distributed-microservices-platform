package com.ecommerce.user.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;

@Entity
@Table(name = "users")
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1, name = "user_type")
    private String userType = "C";

    @Column(nullable = false, name = "user_login")
    private String userLogin;

    @Column(name = "is_root", length = 1, nullable = false)
    private String isRoot = "N";

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email cannot be blank")
    @Column(unique = true)
    private String email;

    @Column(name = "phone", length = 13)
    private String phone;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    private String password;
    @Transient
    private String password2;

    @Transient
    private Boolean updateProfile = false;

    @Column(name = "created_at", updatable = false, insertable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private String createdAt;

    @Column(name = "status", length = 1, nullable = false)
    private String status = "A";

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserProfile> profiles = new ArrayList<>();

    public String getUserLogin() {
        return userLogin;
    }

    public void setUserLogin(String userLogin) {
        this.userLogin = userLogin;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIsRoot() {
        return isRoot;
    }

    public void setIsRoot(String isRoot) {
        this.isRoot = isRoot;
    }

    public Boolean getUpdateProfile() {
        return updateProfile;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword2() {
        return password2;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<UserProfile> getProfiles() {
        return profiles;
    }

    public void updateProfiles(List<UserProfile> newProfiles) {
        Map<Long, UserProfile> existingProfiles = this.profiles.stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(p -> p.getId(), Function.identity()));

        Set<Long> incomingIds = newProfiles.stream()
                .map(p -> p.getId())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // Remove profiles missing from incoming data
        this.profiles.removeIf(p -> p.getId() != null && !incomingIds.contains(p.getId()));

        // Update existing or add new profiles
        for (UserProfile incoming : newProfiles) {

            if (incoming.getId() == null) {
                incoming.setUser(this);
                this.profiles.add(incoming);
                continue;
            }

            UserProfile existing = existingProfiles.get(incoming.getId());

            if (existing != null) {
                BeanUtils.copyProperties(incoming, existing, "id", "user");
            }
        }
    }
}