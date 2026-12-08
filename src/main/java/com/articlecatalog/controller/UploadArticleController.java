package com.articlecatalog.controller;

import com.articlecatalog.dto.ArticleForm;
import com.articlecatalog.exception.InvalidFileException;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import com.articlecatalog.util.FileUtil;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UploadArticleController {

    private final ArticleService articleService;

    public UploadArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles/new")
    public String uploadForm(Model model) {
        if (!model.containsAttribute("articleForm")) {
            model.addAttribute("articleForm", new ArticleForm());
        }
        return "upload";
    }

    @PostMapping("/articles")
    public String upload(@Valid @ModelAttribute("articleForm") ArticleForm form,
                         BindingResult binding,
                         @RequestParam(name = "file", required = false) MultipartFile file,
                         @AuthenticationPrincipal AppUserPrincipal principal,
                         RedirectAttributes redirectAttributes) {

        try {
            FileUtil.validatePdf(file);
        } catch (InvalidFileException e) {
            binding.reject("file.invalid", e.getMessage());
        }
        if (binding.hasErrors()) {
            return "upload";
        }

        try {
            articleService.create(form, file, principal);
        } catch (IllegalArgumentException e) {
            binding.reject("metadata.invalid", e.getMessage());
            return "upload";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Статья успешно загружена");
        return "redirect:/articles";
    }
}