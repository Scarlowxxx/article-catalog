package com.articlecatalog.controller;

import com.articlecatalog.dto.ArticleSearchForm;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ListArticlesController {

    private final ArticleService articleService;

    public ListArticlesController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/articles";
    }

    @GetMapping("/articles")
    public String list(Model model, @AuthenticationPrincipal AppUserPrincipal principal) {
        model.addAttribute("articles", articleService.listAvailable(principal));
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("searchForm", new ArticleSearchForm());
        model.addAttribute("searchActive", false);
        return "articles";
    }
}