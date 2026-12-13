package com.articlecatalog.service;

import com.articlecatalog.exception.LoginAlreadyExistsException;
import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.AppUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userRepository, passwordEncoder);
    }

    private User user(long id, String login, Role role) {
        User u = User.create(login, "$2a$10$fakehash", role);
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private AppUserPrincipal principal(long id, Role role) {
        return new AppUserPrincipal(user(id, "admin" + id, role));
    }

    @Test
    @DisplayName("Регистрация: роль USER, пароль сохраняется как хэш")
    void shouldRegisterWithUserRoleAndHashedPassword() {
        when(userRepository.existsByLogin("nikita")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = userService.register("  Nikita  ", "secret123");

        assertThat(created.getLogin()).isEqualTo("nikita");
        assertThat(created.getRole()).isEqualTo(Role.USER);
        assertThat(created.getPasswordHash()).isEqualTo("$2a$10$encoded");
        assertThat(created.isEnabled()).isTrue();
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Регистрация с занятым логином отклоняется")
    void shouldRejectDuplicateLogin() {
        when(userRepository.existsByLogin("nikita")).thenReturn(true);

        assertThatThrownBy(() -> userService.register("nikita", "secret123"))
                .isInstanceOf(LoginAlreadyExistsException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Аутентификация: principal содержит id и роль ADMIN")
    void shouldLoadUserWithAuthority() {
        when(userRepository.findByLogin("chief")).thenReturn(Optional.of(user(5L, "chief", Role.ADMIN)));

        AppUserPrincipal principal = (AppUserPrincipal) userService.loadUserByUsername("Chief");

        assertThat(principal.getId()).isEqualTo(5L);
        assertThat(principal.isAdmin()).isTrue();
        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Аутентификация неизвестного логина отклоняется")
    void shouldRejectUnknownLogin() {
        when(userRepository.findByLogin("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsername("ghost"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("Администратор не может изменить собственную роль")
    void adminCannotChangeOwnRole() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, "admin1", Role.ADMIN)));

        assertThatThrownBy(() -> userService.changeRole(1L, Role.USER, principal(1L, Role.ADMIN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("собственную роль");
    }

    @Test
    @DisplayName("Администратор не может заблокировать сам себя")
    void adminCannotBlockHimself() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L, "admin1", Role.ADMIN)));

        assertThatThrownBy(() -> userService.setEnabled(1L, false, principal(1L, Role.ADMIN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("собственный аккаунт");
    }

    @Test
    @DisplayName("Администратор может заблокировать обычного пользователя")
    void adminCanBlockRegularUser() {
        User target = user(2L, "nikita", Role.USER);
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));

        userService.setEnabled(2L, false, principal(1L, Role.ADMIN));

        assertThat(target.isEnabled()).isFalse();
        verify(userRepository).save(target);
    }
}