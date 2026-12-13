package com.articlecatalog.controller;

import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.security.AppUserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LoginControllerTest {

    private final LoginController controller = new LoginController();

    private Authentication authenticated() {
        User user = User.create("nikita", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 1L);
        AppUserPrincipal principal = new AppUserPrincipal(user);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    @DisplayName("Авторизованный пользователь с /login уходит в каталог")
    void authenticatedUserIsRedirectedToCatalog() {
        assertThat(controller.loginPage(authenticated())).isEqualTo("redirect:/articles");
    }

    @Test
    @DisplayName("Без аутентификации показывается форма входа")
    void anonymousUserSeesLoginPage() {
        assertThat(controller.loginPage(null)).isEqualTo("login");
    }

    @Test
    @DisplayName("Анонимный токен не считается авторизацией")
    void anonymousTokenSeesLoginPage() {
        Authentication anonymous = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        assertThat(controller.loginPage(anonymous)).isEqualTo("login");
    }
}