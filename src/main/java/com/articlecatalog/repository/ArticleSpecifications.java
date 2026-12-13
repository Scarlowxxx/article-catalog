package com.articlecatalog.repository;

import com.articlecatalog.dto.ArticleSearchCriteria;
import com.articlecatalog.model.Article;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Построение условий поиска по библиографическим данным (п. 3.6 ТЗ). */
public final class ArticleSpecifications {

    private ArticleSpecifications() {
    }

    public static Specification<Article> search(ArticleSearchCriteria criteria) {
        return (root, query, cb) -> {
            if (criteria.viewerId() == null) {
                return cb.disjunction(); // не авторизован — ничего не доступно
            }

            List<Predicate> predicates = new ArrayList<>();

            if (!criteria.viewerIsAdmin()) {
                // статья расшарена текущему пользователю?
                Subquery<Long> shared = query.subquery(Long.class);
                Root<Article> sharedArticle = shared.from(Article.class);
                Join<Article, Object> sharedUser = sharedArticle.join("sharedWith");
                shared.select(sharedArticle.get("id"));
                shared.where(cb.and(
                        cb.equal(sharedArticle.get("id"), root.get("id")),
                        cb.equal(sharedUser.get("id"), criteria.viewerId())
                ));

                // публичная ИЛИ своя ИЛИ расшаренная
                predicates.add(cb.or(
                        cb.isTrue(root.get("isPublic")),
                        cb.equal(root.get("owner").get("id"), criteria.viewerId()),
                        cb.exists(shared)
                ));
            }

            addContains(predicates, cb, root.get("title"), criteria.title());
            addContains(predicates, cb, root.get("authors"), criteria.authors());
            addContains(predicates, cb, root.get("keywords"), criteria.keywords());

            if (criteria.publicationYear() != null) {
                predicates.add(cb.equal(root.get("publicationYear"), criteria.publicationYear()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /** Регистронезависимое вхождение подстроки; спецсимволы LIKE экранируются. */
    private static void addContains(List<Predicate> predicates, CriteriaBuilder cb,
                                    Expression<String> path, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        String escaped = value.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        predicates.add(cb.like(cb.lower(path), "%" + escaped + "%", '\\'));
    }
}