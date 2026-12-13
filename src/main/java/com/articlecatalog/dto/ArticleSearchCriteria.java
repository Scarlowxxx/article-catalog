package com.articlecatalog.dto;

/** Условия поиска + сведения о том, кто ищет (для фильтрации по правам). */
public record ArticleSearchCriteria(
        String title,
        String authors,
        String keywords,
        Integer publicationYear,
        Long viewerId,
        boolean viewerIsAdmin) {
}