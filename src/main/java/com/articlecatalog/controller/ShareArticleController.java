package com.articlecatalog.controller;

import com.articlecatalog.exception.UserNotFoundException;
import com.articlecatalog.model.User;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShareArticleController {

    private final ArticleService articleService;

    public ShareArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @PostMapping("/articles/{id}/visibility")
    public String changeVisibility(@PathVariable Long id,
                                   @RequestParam("isPublic") boolean isPublic,
                                   @AuthenticationPrincipal AppUserPrincipal principal,
                                   RedirectAttributes redirectAttributes) {
        articleService.changeVisibility(id, isPublic, principal);
        redirectAttributes.addFlashAttribute("successMessage",
                isPublic ? "Статья снова видна всем пользователям" : "Статья сделана приватной");
        return "redirect:/articles/" + id;
    }

    @PostMapping("/articles/{id}/shares")
    public String share(@PathVariable Long id,
                        @RequestParam("login") String login,
                        @AuthenticationPrincipal AppUserPrincipal principal,
                        RedirectAttributes redirectAttributes) {
        try {
            articleService.shareWith(id, login, principal);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Доступ открыт пользователю " + User.normalizeLogin(login));
        } catch (UserNotFoundException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/articles/" + id;
    }

    @PostMapping("/articles/{id}/shares/{userId}/delete")
    public String revoke(@PathVariable Long id,
                         @PathVariable Long userId,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        articleService.revokeShare(id, userId, principal);
        redirectAttributes.addFlashAttribute("successMessage", "Доступ отозван");
        return "redirect:/articles/" + id;
    }
}