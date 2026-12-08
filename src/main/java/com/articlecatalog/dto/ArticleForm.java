package com.articlecatalog.dto;

import com.articlecatalog.model.Article;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Форма библиографических метаданных (п. 3.2, 3.4 ТЗ). */
public class ArticleForm {

    @NotBlank(message = "Введите название статьи")
    @Size(max = 500, message = "Название: не более 500 символов")
    private String title;

    @NotBlank(message = "Укажите авторов")
    @Size(max = 500, message = "Авторы: не более 500 символов")
    private String authors;

    @NotNull(message = "Укажите год публикации")
    @Min(value = 1500, message = "Год не может быть меньше 1500")
    @Max(value = 2100, message = "Год не может быть больше 2100")
    private Integer publicationYear;

    @NotBlank(message = "Укажите ключевые слова")
    @Size(max = 500, message = "Ключевые слова: не более 500 символов")
    private String keywords;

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

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

        /** Заполнение формы существующими метаданными статьи. */
    public static ArticleForm from(Article article) {
        ArticleForm form = new ArticleForm();
        form.setTitle(article.getTitle());
        form.setAuthors(article.getAuthors());
        form.setPublicationYear(article.getPublicationYear());
        form.setKeywords(article.getKeywords());
        return form;
    }
}