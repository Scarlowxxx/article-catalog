package com.articlecatalog.service;

import com.articlecatalog.dto.ArticleForm;
import com.articlecatalog.exception.ArticleNotFoundException;
import com.articlecatalog.model.Article;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.util.FileUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final ArticleAccessService accessService;
    private final FileStorageService fileStorageService;

    public ArticleService(ArticleRepository articleRepository,
                          UserRepository userRepository,
                          ArticleAccessService accessService,
                          FileStorageService fileStorageService) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.accessService = accessService;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<Article> listAvailable(AppUserPrincipal user) {
        return articleRepository.findAllByOrderByIdDesc().stream()
                .filter(article -> accessService.canView(article, user))
                .toList();
    }

    @Transactional(readOnly = true)
    public Article getForView(Long id, AppUserPrincipal user) {
        Article article = articleRepository.findWithOwnerById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
        if (!accessService.canView(article, user)) {
            throw new AccessDeniedException("Нет прав на просмотр этой статьи");
        }
        return article;
    }

    /** Создание статьи: владелец назначается автоматически (п. 3.2 ТЗ). */
    @Transactional
    public Article create(ArticleForm form, MultipartFile file, AppUserPrincipal principal) {
        User owner = userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalStateException("Текущий пользователь не найден"));
        if (form.getPublicationYear() == null) {
            throw new IllegalArgumentException("Год публикации — обязательное поле");
        }

        String storedName = fileStorageService.store(file);
        try {
            Article article = Article.create(owner,
                    form.getTitle(),
                    form.getAuthors(),
                    form.getPublicationYear(),
                    form.getKeywords(),
                    FileUtil.originalName(file.getOriginalFilename()),
                    storedName,
                    file.getSize());
            return articleRepository.save(article);
        } catch (RuntimeException e) {
            // запись в БД не состоялась — убираем уже сохранённый файл
            fileStorageService.deleteQuietly(storedName);
            throw e;
        }
    }
}