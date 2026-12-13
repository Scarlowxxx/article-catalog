package com.articlecatalog.controller;

import com.articlecatalog.security.SecurityUtils;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        // авторизованному пользователю форма входа не нужна
        if (SecurityUtils.isAuthenticated(authentication)) {
            return "redirect:/articles";
        }
        return "login";
    }
}