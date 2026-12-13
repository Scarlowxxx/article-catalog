package com.articlecatalog.service;

import com.articlecatalog.dto.ArticleForm;
import com.articlecatalog.model.Article;
import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.repository.UserRepository;
import com.articlecatalog.security.AppUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final Long ARTICLE_ID = 10L;

    @Mock
    private ArticleRepository articleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FileStorageService fileStorageService;

    private ArticleService articleService;

    private AppUserPrincipal owner;
    private AppUserPrincipal stranger;
    private AppUserPrincipal admin;
    private Article article;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository, userRepository,
                new ArticleAccessService(), fileStorageService, new PdfTextExtractorService());

        owner = principal(1L, Role.USER);
        stranger = principal(2L, Role.USER);
        admin = principal(99L, Role.ADMIN);

        User ownerEntity = User.create("owner", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(ownerEntity, "id", 1L);

        article = Article.create(ownerEntity, "Исходное название", "Иванов И.И.", 2024,
                "исходные ключи", "a.pdf", "stored-file.pdf", 100L);
        ReflectionTestUtils.setField(article, "id", ARTICLE_ID);
    }

    private AppUserPrincipal principal(long id, Role role) {
        User user = User.create("user" + id, "$2a$10$fakehash", role);
        ReflectionTestUtils.setField(user, "id", id);
        return new AppUserPrincipal(user);
    }

    private ArticleForm form(String title) {
        ArticleForm form = new ArticleForm();
        form.setTitle(title);
        form.setAuthors("Петров П.П.");
        form.setPublicationYear(2025);
        form.setKeywords("новые ключи");
        return form;
    }

    private void stubArticleLookup() {
        when(articleRepository.findWithOwnerById(ARTICLE_ID)).thenReturn(Optional.of(article));
    }

    @Test
    @DisplayName("Владелец может редактировать свою статью")
    void ownerCanUpdateOwnArticle() {
        stubArticleLookup();

        articleService.update(ARTICLE_ID, form("Новое название"), owner);

        assertThat(article.getTitle()).isEqualTo("Новое название");
        assertThat(article.getPublicationYear()).isEqualTo(2025);
        assertThat(article.getKeywords()).isEqualTo("новые ключи");
        assertThat(article.getOwnerId()).isEqualTo(1L);
        assertThat(article.getStoredFileName()).isEqualTo("stored-file.pdf"); // PDF не заменён
    }

    @Test
    @DisplayName("Чужая статья недоступна для редактирования")
    void strangerCannotUpdateForeignArticle() {
        stubArticleLookup();

        assertThatThrownBy(() -> articleService.update(ARTICLE_ID, form("Взлом"), stranger))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(article.getTitle()).isEqualTo("Исходное название");
    }

    @Test
    @DisplayName("Владелец может удалить свою статью: удаляется запись и файл")
    void ownerCanDeleteOwnArticle() {
        stubArticleLookup();

        articleService.delete(ARTICLE_ID, owner);

        verify(articleRepository).delete(article);
        verify(fileStorageService).delete("stored-file.pdf");
    }

    @Test
    @DisplayName("Чужая статья недоступна для удаления")
    void strangerCannotDeleteForeignArticle() {
        stubArticleLookup();

        assertThatThrownBy(() -> articleService.delete(ARTICLE_ID, stranger))
                .isInstanceOf(AccessDeniedException.class);

        verify(articleRepository, never()).delete(any(Article.class));
        verifyNoInteractions(fileStorageService);
    }

    @Test
    @DisplayName("Администратор может удалить любую статью")
    void adminCanDeleteForeignArticle() {
        stubArticleLookup();

        articleService.delete(ARTICLE_ID, admin);

        verify(articleRepository).delete(article);
        verify(fileStorageService).delete("stored-file.pdf");
    }

    @Test
    @DisplayName("Владелец может открыть доступ другому пользователю")
    void ownerCanShareArticle() {
        stubArticleLookup();
        User guest = User.create("guest", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(guest, "id", 2L);
        when(userRepository.findByLogin("guest")).thenReturn(Optional.of(guest));

        articleService.shareWith(ARTICLE_ID, "guest", owner);

        assertThat(article.isSharedWith(2L)).isTrue();
    }

    @Test
    @DisplayName("Нельзя открыть доступ владельцу — у него он уже есть")
    void cannotShareWithOwner() {
        stubArticleLookup();
        when(userRepository.findByLogin("owner")).thenReturn(Optional.of(article.getOwner()));

        assertThatThrownBy(() -> articleService.shareWith(ARTICLE_ID, "owner", owner))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Чужую статью нельзя расшаривать")
    void strangerCannotShareForeignArticle() {
        stubArticleLookup();

        assertThatThrownBy(() -> articleService.shareWith(ARTICLE_ID, "guest", stranger))
                .isInstanceOf(AccessDeniedException.class);
    }
}