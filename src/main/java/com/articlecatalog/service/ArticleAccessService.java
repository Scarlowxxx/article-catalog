package com.articlecatalog.service;

import com.articlecatalog.model.Article;
import com.articlecatalog.security.AppUserPrincipal;
import org.springframework.stereotype.Service;

/**
 * Централизованная проверка прав владельца (п. 3.7 ТЗ).
 * Вызывается сервером на каждом действии, а не только при отрисовке кнопок.
 */
@Service
public class ArticleAccessService {

    /** Просмотр: публичная статья, своя статья или администратор. */
    public boolean canView(Article article, AppUserPrincipal user) {
        if (user == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }
        if (article.isOwnedBy(user.getId())) {
            return true;
        }
        return article.isPublic();
        // На Дне 4 сюда добавится проверка шаринга для приватных статей.
    }

    /** Редактирование и удаление: только владелец или администратор (п. 3.4, 3.5 ТЗ). */
    public boolean canModify(Article article, AppUserPrincipal user) {
        if (user == null) {
            return false;
        }
        return article.isOwnedBy(user.getId()) || user.isAdmin();
    }
}