package com.articlecatalog.controller;

import com.articlecatalog.model.Article;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.service.ArticleService;
import com.articlecatalog.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.charset.StandardCharsets;

@Controller
public class DownloadArticleController {

    private final ArticleService articleService;
    private final FileStorageService fileStorageService;

    public DownloadArticleController(ArticleService articleService, FileStorageService fileStorageService) {
        this.articleService = articleService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/articles/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id,
                                             @AuthenticationPrincipal AppUserPrincipal principal) {
        Article article = articleService.getForView(id, principal);
        Resource resource = fileStorageService.load(article.getStoredFileName());

        String disposition = ContentDisposition.attachment()
                .filename(article.getOriginalFileName(), StandardCharsets.UTF_8)
                .build()
                .toString();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .contentLength(article.getFileSize())
                .body(resource);
    }
}