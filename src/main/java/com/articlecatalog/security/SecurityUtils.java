package com.articlecatalog.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Единая точка определения текущего авторизованного пользователя. */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AppUserPrincipal principalOf(Authentication authentication) {
        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof AppUserPrincipal principal) {
            return principal;
        }
        return null;
    }

    public static boolean isAuthenticated(Authentication authentication) {
        return principalOf(authentication) != null;
    }

    public static AppUserPrincipal currentUser() {
        return principalOf(SecurityContextHolder.getContext().getAuthentication());
    }
}