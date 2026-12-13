package com.articlecatalog.controller;

import com.articlecatalog.dto.AdminUserRow;
import com.articlecatalog.exception.UserNotFoundException;
import com.articlecatalog.model.Role;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import com.articlecatalog.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final ArticleService articleService;
    private final ArticleRepository articleRepository;

    public AdminController(UserService userService,
                           ArticleService articleService,
                           ArticleRepository articleRepository) {
        this.userService = userService;
        this.articleService = articleService;
        this.articleRepository = articleRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.countUsers());
        model.addAttribute("adminCount", userService.countAdmins());
        model.addAttribute("articleCount", articleRepository.count());
        model.addAttribute("publicCount", articleRepository.countByVisibility(true));
        model.addAttribute("privateCount", articleRepository.countByVisibility(false));
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        Map<Long, Long> counts = articleRepository.countGroupedByOwner().stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));

        List<AdminUserRow> rows = userService.listAll().stream()
                .map(user -> new AdminUserRow(user, counts.getOrDefault(user.getId(), 0L)))
                .toList();

        model.addAttribute("rows", rows);
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam("role") Role role,
                             @AuthenticationPrincipal AppUserPrincipal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.changeRole(id, role, principal);
            redirectAttributes.addFlashAttribute("successMessage", "Роль пользователя обновлена");
        } catch (UserNotFoundException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String setEnabled(@PathVariable Long id,
                             @RequestParam("enabled") boolean enabled,
                             @AuthenticationPrincipal AppUserPrincipal principal,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.setEnabled(id, enabled, principal);
            redirectAttributes.addFlashAttribute("successMessage",
                    enabled ? "Пользователь разблокирован" : "Пользователь заблокирован");
        } catch (UserNotFoundException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/articles")
    public String articles(Model model, @AuthenticationPrincipal AppUserPrincipal principal) {
        // администратор видит все статьи, включая приватные
        model.addAttribute("articles", articleService.listAvailable(principal));
        model.addAttribute("currentUserId", principal.getId());
        return "admin/articles";
    }
}