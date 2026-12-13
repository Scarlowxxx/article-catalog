package com.articlecatalog.repository;

import com.articlecatalog.dto.ArticleSearchCriteria;
import com.articlecatalog.model.Article;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Subquery;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class ArticleSpecificationsTest {

    private Root<Article> root;
    private CriteriaQuery<?> query;
    private CriteriaBuilder cb;

    private Path<String> titlePath;
    private Path<String> authorsPath;
    private Path<String> keywordsPath;
    private Path<Integer> yearPath;
    private Path<Boolean> publicPath;
    private Path<Object> ownerPath;
    private Path<Object> ownerIdPath;

    private Expression<String> lowerTitle;
    private Expression<String> lowerAuthors;
    private Expression<String> lowerKeywords;

    private Subquery<Long> subquery;
    private Root<Article> shareRoot;
    private Join<Article, Object> shareJoin;

    @BeforeEach
    void setUp() {
        root = mock(Root.class);
        query = mock(CriteriaQuery.class);
        cb = mock(CriteriaBuilder.class);

        titlePath = mock(Path.class);
        authorsPath = mock(Path.class);
        keywordsPath = mock(Path.class);
        yearPath = mock(Path.class);
        publicPath = mock(Path.class);
        ownerPath = mock(Path.class);
        ownerIdPath = mock(Path.class);

        lowerTitle = mock(Expression.class);
        lowerAuthors = mock(Expression.class);
        lowerKeywords = mock(Expression.class);

        when(root.<String>get("title")).thenReturn(titlePath);
        when(root.<String>get("authors")).thenReturn(authorsPath);
        when(root.<String>get("keywords")).thenReturn(keywordsPath);
        when(root.<Integer>get("publicationYear")).thenReturn(yearPath);
        when(root.<Boolean>get("isPublic")).thenReturn(publicPath);
        when(root.get("owner")).thenReturn(ownerPath);
        when(ownerPath.get("id")).thenReturn(ownerIdPath);

        when(cb.lower(titlePath)).thenReturn(lowerTitle);
        when(cb.lower(authorsPath)).thenReturn(lowerAuthors);
        when(cb.lower(keywordsPath)).thenReturn(lowerKeywords);

        subquery = mock(Subquery.class);
        shareRoot = mock(Root.class);
        shareJoin = mock(Join.class);

        doReturn(subquery).when(query).subquery(Long.class);
        doReturn(shareRoot).when(subquery).from(Article.class);
        doReturn(shareJoin).when(shareRoot).join("sharedWith");
    }

    private ArticleSearchCriteria criteria(String title, String authors, String keywords, Integer year) {
        return new ArticleSearchCriteria(title, authors, keywords, year, 1L, true);
    }

    @Test
    @DisplayName("Поиск по названию: регистронезависимое вхождение подстроки")
    void shouldFilterByTitle() {
        ArticleSpecifications.search(criteria("Java", null, null, null)).toPredicate(root, query, cb);
        verify(cb).like(lowerTitle, "%java%", '\\');
    }

    @Test
    @DisplayName("Поиск по авторам")
    void shouldFilterByAuthors() {
        ArticleSpecifications.search(criteria(null, "Иванов", null, null)).toPredicate(root, query, cb);
        verify(cb).like(lowerAuthors, "%иванов%", '\\');
    }

    @Test
    @DisplayName("Поиск по ключевым словам")
    void shouldFilterByKeywords() {
        ArticleSpecifications.search(criteria(null, null, "Нейронные", null)).toPredicate(root, query, cb);
        verify(cb).like(lowerKeywords, "%нейронные%", '\\');
    }

    @Test
    @DisplayName("Поиск по году: точное совпадение")
    void shouldFilterByYear() {
        ArticleSpecifications.search(criteria(null, null, null, 2024)).toPredicate(root, query, cb);
        verify(cb).equal(yearPath, 2024);
    }

    @Test
    @DisplayName("Комбинированный поиск по всем четырём полям")
    void shouldCombineAllFilters() {
        ArticleSpecifications.search(criteria("Java", "Иванов", "сеть", 2024)).toPredicate(root, query, cb);
        verify(cb).like(lowerTitle, "%java%", '\\');
        verify(cb).like(lowerAuthors, "%иванов%", '\\');
        verify(cb).like(lowerKeywords, "%сеть%", '\\');
        verify(cb).equal(yearPath, 2024);
    }

    @Test
    @DisplayName("Обычный пользователь видит только публичные и свои статьи")
    void shouldRestrictVisibilityForRegularUser() {
        ArticleSearchCriteria criteria = new ArticleSearchCriteria(null, null, null, null, 7L, false);
        ArticleSpecifications.search(criteria).toPredicate(root, query, cb);
        verify(cb).isTrue(publicPath);
        verify(cb).equal(ownerIdPath, 7L);
    }

    @Test
    @DisplayName("В выдачу попадают и расшаренные пользователю статьи")
    void shouldIncludeSharedArticles() {
        ArticleSearchCriteria criteria = new ArticleSearchCriteria(null, null, null, null, 7L, false);
        ArticleSpecifications.search(criteria).toPredicate(root, query, cb);

        verify(query).subquery(Long.class);
        verify(shareRoot).join("sharedWith");
        verify(cb).exists(subquery);
    }
}