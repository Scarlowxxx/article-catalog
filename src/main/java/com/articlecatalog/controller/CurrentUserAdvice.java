package com.articlecatalog.controller;

import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.security.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    public AppUserPrincipal currentUser(Authentication authentication) {
        return SecurityUtils.principalOf(authentication);
    }
}