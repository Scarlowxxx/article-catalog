package com.articlecatalog.controller;

import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RegisterControllerTest {

    private final RegisterController controller = new RegisterController(mock(UserService.class));

    private Authentication authenticated() {
        User user = User.create("nikita", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(user, "id", 1L);
        AppUserPrincipal principal = new AppUserPrincipal(user);
        return new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    @DisplayName("Авторизованный пользователь с /register уходит в каталог")
    void authenticatedUserIsRedirectedFromRegister() {
        assertThat(controller.registerPage(authenticated(), new ExtendedModelMap()))
                .isEqualTo("redirect:/articles");
    }

    @Test
    @DisplayName("Гостю показывается форма регистрации с пустой формой в модели")
    void guestSeesRegisterForm() {
        Model model = new ExtendedModelMap();
        assertThat(controller.registerPage(null, model)).isEqualTo("register");
        assertThat(model.containsAttribute("registerForm")).isTrue();
    }
}