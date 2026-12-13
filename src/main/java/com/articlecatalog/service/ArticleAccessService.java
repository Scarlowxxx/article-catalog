package com.articlecatalog.service;

import com.articlecatalog.model.Article;
import com.articlecatalog.security.AppUserPrincipal;
import org.springframework.stereotype.Service;

/**
 * Централизованная проверка прав (п. 3.7 ТЗ).
 * Вызывается сервером на каждом действии, а не только при отрисовке кнопок.
 */
@Service
public class ArticleAccessService {

    /** Просмотр: публичная, своя, расшаренная текущему пользователю, либо администратор. */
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
        if (article.isPublic()) {
            return true;
        }
        return article.isSharedWith(user.getId());
    }

    /** Изменение и удаление: только владелец или администратор. Шаринг прав не даёт. */
    public boolean canModify(Article article, AppUserPrincipal user) {
        if (user == null) {
            return false;
        }
        return article.isOwnedBy(user.getId()) || user.isAdmin();
    }
}