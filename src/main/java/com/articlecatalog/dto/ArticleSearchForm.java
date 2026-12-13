package com.articlecatalog.dto;

/** Форма поиска: все поля необязательные (п. 3.6 ТЗ). */
public class ArticleSearchForm {

    private String title;
    private String authors;
    private String keywords;
    private Integer publicationYear;
    private String fullTextQuery;

    public boolean isEmpty() {
        return (title == null || title.isBlank())
                && (authors == null || authors.isBlank())
                && (keywords == null || keywords.isBlank())
                && (fullTextQuery == null || fullTextQuery.isBlank())
                && publicationYear == null;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getFullTextQuery() {
        return fullTextQuery;
    }

    public void setFullTextQuery(String fullTextQuery) {
        this.fullTextQuery = fullTextQuery;
    }
}