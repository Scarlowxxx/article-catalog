package com.articlecatalog.security;

import com.articlecatalog.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Проверяет, что аккаунт всё ещё активен и роль не изменилась.
 * Если администратор заблокировал пользователя или сменил ему роль —
 * сессия завершается немедленно, а не при следующем входе.
 */
public class ActiveUserFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public ActiveUserFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof AppUserPrincipal principal) {

            boolean stillValid = userRepository.findById(principal.getId())
                    .map(user -> user.isEnabled() && user.getRole() == principal.getRole())
                    .orElse(false);

            if (!stillValid) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                SecurityContextHolder.clearContext();

                // гасим cookie «запомнить меня», иначе вход восстановится автоматически
                Cookie rememberMe = new Cookie("remember-me", null);
                rememberMe.setPath("/");
                rememberMe.setMaxAge(0);
                response.addCookie(rememberMe);

                response.sendRedirect(request.getContextPath() + "/login?sessionChanged");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}