package com.articlecatalog.controller;

import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DeleteArticleController {

    private final ArticleService articleService;

    public DeleteArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @PostMapping("/articles/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirectAttributes) {
        articleService.delete(id, principal);
        redirectAttributes.addFlashAttribute("successMessage", "Статья и её PDF-файл удалены");
        return "redirect:/articles";
    }
}