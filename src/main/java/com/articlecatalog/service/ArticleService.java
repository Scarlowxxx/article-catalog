package com.articlecatalog.service;

import com.articlecatalog.dto.ArticleForm;
import com.articlecatalog.dto.ArticleSearchCriteria;
import com.articlecatalog.dto.ArticleSearchForm;
import com.articlecatalog.exception.ArticleNotFoundException;
import com.articlecatalog.model.Article;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.repository.ArticleSpecifications;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.util.FileUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.articlecatalog.dto.ArticleSearchCriteria;
import com.articlecatalog.dto.ArticleSearchForm;
import com.articlecatalog.repository.ArticleSpecifications;
import org.springframework.data.domain.Sort;
import com.articlecatalog.exception.UserNotFoundException;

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

        /** Каталог без фильтров — тот же поиск, но с пустыми условиями. */
    @Transactional(readOnly = true)
    public List<Article> listAvailable(AppUserPrincipal user) {
        return search(new ArticleSearchForm(), user);
    }

    /** Поиск по названию, авторам, ключевым словам и году (п. 3.6 ТЗ). */
    @Transactional(readOnly = true)
    public List<Article> search(ArticleSearchForm form, AppUserPrincipal user) {
        ArticleSearchCriteria criteria = new ArticleSearchCriteria(
                form.getTitle(),
                form.getAuthors(),
                form.getKeywords(),
                form.getPublicationYear(),
                user == null ? null : user.getId(),
                user != null && user.isAdmin());

        return articleRepository.findAll(
                ArticleSpecifications.search(criteria),
                Sort.by(Sort.Direction.DESC, "id"));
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

        /** Статья для изменения: только владелец или администратор (п. 3.4, 3.7 ТЗ). */
    @Transactional(readOnly = true)
    public Article getForEdit(Long id, AppUserPrincipal user) {
        Article article = articleRepository.findWithOwnerById(id)
                .orElseThrow(() -> new ArticleNotFoundException(id));
        if (!accessService.canModify(article, user)) {
            throw new AccessDeniedException("Изменять и удалять можно только собственные статьи");
        }
        return article;
    }

    /** Изменение метаданных. PDF-файл не заменяется (п. 3.4 ТЗ). */
    @Transactional
    public Article update(Long id, ArticleForm form, AppUserPrincipal principal) {
        Article article = getForEdit(id, principal);
        if (form.getPublicationYear() == null) {
            throw new IllegalArgumentException("Год публикации — обязательное поле");
        }
        article.updateMetadata(form.getTitle(), form.getAuthors(),
                form.getPublicationYear(), form.getKeywords());
        // сущность под управлением JPA — изменения уйдут в БД при коммите транзакции
        return article;
    }

    /** Удаление записи и PDF-файла (п. 3.5 ТЗ). */
    @Transactional
    public void delete(Long id, AppUserPrincipal principal) {
        Article article = getForEdit(id, principal);
        articleRepository.delete(article);
        articleRepository.flush();               // если БД откажет — файл останется целым
        fileStorageService.delete(article.getStoredFileName());
    }

    /** Переключение режима «публичная / приватная». */
    @Transactional
    public void changeVisibility(Long id, boolean isPublic, AppUserPrincipal principal) {
        Article article = getForEdit(id, principal);
        article.setPublic(isPublic);
    }

    /** Открыть доступ пользователю по логину (п. 11.1, пункт 9). */
    @Transactional
    public void shareWith(Long id, String login, AppUserPrincipal principal) {
        Article article = getForEdit(id, principal);
        String normalized = User.normalizeLogin(login);
        User target = userRepository.findByLogin(normalized)
                .orElseThrow(() -> new UserNotFoundException(normalized));
        article.shareWith(target);
    }

    /** Отозвать доступ. */
    @Transactional
    public void revokeShare(Long id, Long userId, AppUserPrincipal principal) {
        Article article = getForEdit(id, principal);
        article.revokeShare(userId);
    }
}