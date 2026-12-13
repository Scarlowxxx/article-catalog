package com.articlecatalog.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "users")
public class User {

    public static final int LOGIN_MIN_LENGTH = 3;
    public static final int LOGIN_MAX_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login", nullable = false, unique = true, length = LOGIN_MAX_LENGTH)
    private String login;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Требуется Hibernate. */
    protected User() {
    }

    private User(String login, String passwordHash, Role role) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = true;
        this.createdAt = LocalDateTime.now();
    }

    public static User create(String rawLogin, String passwordHash, Role role) {
        String login = normalizeLogin(rawLogin);
        validateLogin(login);
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Хэш пароля не может быть пустым");
        }
        if (role == null) {
            throw new IllegalArgumentException("Роль пользователя обязательна");
        }
        return new User(login, passwordHash, role);
    }

    /** Логин приводим к нижнему регистру: Nikita и nikita — один и тот же аккаунт. */
    public static String normalizeLogin(String rawLogin) {
        return rawLogin == null ? null : rawLogin.trim().toLowerCase(Locale.ROOT);
    }

    private static void validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("Логин не может быть пустым");
        }
        if (login.length() < LOGIN_MIN_LENGTH || login.length() > LOGIN_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Логин должен содержать от " + LOGIN_MIN_LENGTH + " до " + LOGIN_MAX_LENGTH + " символов");
        }
        if (!login.matches("^[a-z0-9_.-]+$")) {
            throw new IllegalArgumentException("Логин может содержать только латинские буквы, цифры и символы _ . -");
        }
    }

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof User other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}