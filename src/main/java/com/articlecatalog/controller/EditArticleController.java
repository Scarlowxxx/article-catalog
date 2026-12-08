package com.articlecatalog.controller;

import com.articlecatalog.dto.ArticleForm;
import com.articlecatalog.model.Article;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EditArticleController {

    private final ArticleService articleService;

    public EditArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal AppUserPrincipal principal,
                           Model model) {
        Article article = articleService.getForEdit(id, principal);
        if (!model.containsAttribute("articleForm")) {
            model.addAttribute("articleForm", ArticleForm.from(article));
        }
        model.addAttribute("article", article);
        return "edit";
    }

    @PostMapping("/articles/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("articleForm") ArticleForm form,
                       BindingResult binding,
                       @AuthenticationPrincipal AppUserPrincipal principal,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        Article article = articleService.getForEdit(id, principal);

        if (binding.hasErrors()) {
            model.addAttribute("article", article);
            return "edit";
        }

        try {
            articleService.update(id, form, principal);
        } catch (IllegalArgumentException e) {
            binding.reject("metadata.invalid", e.getMessage());
            model.addAttribute("article", article);
            return "edit";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Метаданные статьи обновлены");
        return "redirect:/articles/" + id;
    }
}