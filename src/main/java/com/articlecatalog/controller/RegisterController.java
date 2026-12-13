package com.articlecatalog.controller;

import com.articlecatalog.dto.RegisterForm;
import com.articlecatalog.exception.LoginAlreadyExistsException;
import com.articlecatalog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.articlecatalog.security.SecurityUtils;
import org.springframework.security.core.Authentication;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (SecurityUtils.isAuthenticated(authentication)) {
            return "redirect:/articles";
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form,
                           BindingResult binding,
                           RedirectAttributes redirectAttributes) {

        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            binding.rejectValue("confirmPassword", "mismatch", "Пароли не совпадают");
        }
        if (binding.hasErrors()) {
            return "register";
        }

        try {
            userService.register(form.getLogin(), form.getPassword());
        } catch (LoginAlreadyExistsException e) {
            binding.rejectValue("login", "exists", e.getMessage());
            return "register";
        } catch (IllegalArgumentException e) {
            binding.rejectValue("login", "invalid", e.getMessage());
            return "register";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Аккаунт создан. Войдите в систему.");
        return "redirect:/login";
    }
}