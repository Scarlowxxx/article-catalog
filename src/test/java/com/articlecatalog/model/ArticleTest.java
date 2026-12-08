package com.articlecatalog.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArticleTest {

    private User owner(long id) {
        User user = User.create("nikita", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private Article article(User owner) {
        return Article.create(owner,
                "Методы машинного обучения",
                "Иванов И.И., Петров П.П.",
                2024,
                "машинное обучение, нейронные сети",
                "article.pdf",
                "3f2a9c1e-7b4d-4a11-9c2e-1d5f8a7b6c30.pdf",
                2048L);
    }

    @Test
    @DisplayName("Создание статьи: все поля заполнены корректно")
    void shouldCreateArticle() {
        Article a = article(owner(1L));

        assertThat(a.getTitle()).isEqualTo("Методы машинного обучения");
        assertThat(a.getAuthors()).isEqualTo("Иванов И.И., Петров П.П.");
        assertThat(a.getPublicationYear()).isEqualTo(2024);
        assertThat(a.getKeywords()).isEqualTo("машинное обучение, нейронные сети");
        assertThat(a.getOriginalFileName()).isEqualTo("article.pdf");
        assertThat(a.getStoredFileName()).endsWith(".pdf");
        assertThat(a.getFileSize()).isEqualTo(2048L);
        assertThat(a.isPublic()).isTrue();
        assertThat(a.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Изменение метаданных статьи")
    void shouldUpdateMetadata() {
        Article a = article(owner(1L));

        a.updateMetadata("Новое название", "Сидоров С.С.", 2025, "java, spring");

        assertThat(a.getTitle()).isEqualTo("Новое название");
        assertThat(a.getAuthors()).isEqualTo("Сидоров С.С.");
        assertThat(a.getPublicationYear()).isEqualTo(2025);
        assertThat(a.getKeywords()).isEqualTo("java, spring");
        assertThat(a.getUpdatedAt()).isNotNull();
        // PDF не заменяется (п. 3.4 ТЗ)
        assertThat(a.getStoredFileName()).endsWith("1d5f8a7b6c30.pdf");
    }

    @Test
    @DisplayName("Идентификатор владельца сохраняется при изменении статьи")
    void shouldKeepOwnerId() {
        User owner = owner(7L);
        Article a = article(owner);

        assertThat(a.getOwnerId()).isEqualTo(7L);
        assertThat(a.isOwnedBy(7L)).isTrue();
        assertThat(a.isOwnedBy(8L)).isFalse();

        a.updateMetadata("Другое название", "Автор А.А.", 2023, "ключ");

        assertThat(a.getOwnerId()).isEqualTo(7L);
        assertThat(a.getOwner()).isSameAs(owner);
    }

    @Test
    @DisplayName("Валидация обязательных полей")
    void shouldRejectBlankRequiredFields() {
        User owner = owner(1L);

        assertThatThrownBy(() -> Article.create(owner, "   ", "Иванов", 2024, "ключ", "a.pdf", "u.pdf", 10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Название");

        assertThatThrownBy(() -> Article.create(owner, "Название", null, 2024, "ключ", "a.pdf", "u.pdf", 10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Авторы");

        assertThatThrownBy(() -> Article.create(owner, "Название", "Иванов", 2024, " ", "a.pdf", "u.pdf", 10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ключевые слова");

        Article a = article(owner);
        assertThatThrownBy(() -> a.updateMetadata("", "Иванов", 2024, "ключ"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Год публикации вне допустимого диапазона отклоняется")
    void shouldRejectInvalidYear() {
        User owner = owner(1L);

        assertThatThrownBy(() -> Article.create(owner, "Название", "Иванов", 1499, "ключ", "a.pdf", "u.pdf", 10L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Год");

        assertThatThrownBy(() -> Article.create(owner, "Название", "Иванов", 3000, "ключ", "a.pdf", "u.pdf", 10L))
                .isInstanceOf(IllegalArgumentException.class);
    }
}