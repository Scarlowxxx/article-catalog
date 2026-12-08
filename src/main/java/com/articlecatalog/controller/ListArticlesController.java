package com.articlecatalog.controller;

import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.security.AppUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ListArticlesController {

    private final ArticleRepository articleRepository;

    public ListArticlesController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/articles";
    }

    @GetMapping("/articles")
    public String list(Model model, @AuthenticationPrincipal AppUserPrincipal principal) {
        model.addAttribute("articles", articleRepository.findAllByOrderByIdDesc());
        model.addAttribute("currentUserId", principal.getId());
        return "articles";
    }
}