package com.articlecatalog.service;

import com.articlecatalog.exception.ArticleNotFoundException;
import com.articlecatalog.model.Article;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.security.AppUserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final ArticleAccessService accessService;

    public ArticleService(ArticleRepository articleRepository, ArticleAccessService accessService) {
        this.articleRepository = articleRepository;
        this.accessService = accessService;
    }

    /** Каталог: только статьи, доступные пользователю для просмотра (п. 3.1, 3.7 ТЗ). */
    @Transactional(readOnly = true)
    public List<Article> listAvailable(AppUserPrincipal user) {
        return articleRepository.findAllByOrderByIdDesc().stream()
                .filter(article -> accessService.canView(article, user))
                .toList();
    }

    /** Одна статья с проверкой права просмотра. Бросает 404 или 403. */
    @Transactional(readOnly = true)
    public Article getForView(Long id, AppUserPrincipal user) {
        Article article = articleRepository.findWithOwnerById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
        if (!accessService.canView(article, user)) {
            throw new AccessDeniedException("Нет прав на просмотр этой статьи");
        }
        return article;
    }
}