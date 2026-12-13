package com.articlecatalog.controller;

import com.articlecatalog.dto.ArticleSearchForm;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class SearchController {

    private final ArticleService articleService;

    public SearchController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** GET — поиск не меняет данные, ссылку на выдачу можно сохранить в закладки. */
    @GetMapping("/articles/search")
    public String search(@ModelAttribute("searchForm") ArticleSearchForm form,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         Model model) {
        model.addAttribute("articles", articleService.search(form, principal));
        model.addAttribute("currentUserId", principal.getId());
        model.addAttribute("searchActive", !form.isEmpty());
        return "articles";
    }
}