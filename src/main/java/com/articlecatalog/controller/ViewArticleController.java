package com.articlecatalog.controller;

import com.articlecatalog.model.Article;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ViewArticleController {

    private final ArticleService articleService;

    public ViewArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles/{id}")
    public String view(@PathVariable Long id,
                       @AuthenticationPrincipal AppUserPrincipal principal,
                       Model model) {
        Article article = articleService.getForView(id, principal);
        boolean owner = article.isOwnedBy(principal.getId());
        model.addAttribute("article", article);
        model.addAttribute("isOwner", owner);
        model.addAttribute("canManageAccess", owner || principal.isAdmin());
        return "view";
    }
}