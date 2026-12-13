package com.articlecatalog.service;

import com.articlecatalog.model.Article;
import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import com.articlecatalog.security.AppUserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ArticleAccessServiceTest {

    private final ArticleAccessService accessService = new ArticleAccessService();

    private AppUserPrincipal principal(long id, Role role) {
        User user = User.create("user" + id, "$2a$10$fakehash", role);
        ReflectionTestUtils.setField(user, "id", id);
        return new AppUserPrincipal(user);
    }

    private Article article(AppUserPrincipal owner, boolean isPublic) {
        User ownerEntity = User.create(owner.getLogin(), "$2a$10$fakehash", owner.getRole());
        ReflectionTestUtils.setField(ownerEntity, "id", owner.getId());
        Article article = Article.create(ownerEntity, "Название", "Иванов И.И.", 2024,
                "ключ", "a.pdf", UUID.randomUUID() + ".pdf", 100L);
        article.setPublic(isPublic);
        return article;
    }

    @Test
    @DisplayName("Публичную статью видит любой авторизованный пользователь")
    void anyUserCanViewPublicArticle() {
        Article a = article(principal(1L, Role.USER), true);
        assertThat(accessService.canView(a, principal(2L, Role.USER))).isTrue();
    }

    @Test
    @DisplayName("Владелец видит свою приватную статью")
    void ownerCanViewOwnPrivateArticle() {
        AppUserPrincipal owner = principal(1L, Role.USER);
        Article a = article(owner, false);
        assertThat(accessService.canView(a, owner)).isTrue();
    }

    @Test
    @DisplayName("Чужой пользователь не видит приватную статью")
    void strangerCannotViewPrivateArticle() {
        Article a = article(principal(1L, Role.USER), false);
        assertThat(accessService.canView(a, principal(2L, Role.USER))).isFalse();
    }

    @Test
    @DisplayName("Администратор видит любую статью")
    void adminCanViewAnyArticle() {
        Article a = article(principal(1L, Role.USER), false);
        assertThat(accessService.canView(a, principal(99L, Role.ADMIN))).isTrue();
    }

    @Test
    @DisplayName("Изменять статью может только владелец или администратор")
    void onlyOwnerOrAdminCanModify() {
        AppUserPrincipal owner = principal(1L, Role.USER);
        Article a = article(owner, true);

        assertThat(accessService.canModify(a, owner)).isTrue();
        assertThat(accessService.canModify(a, principal(99L, Role.ADMIN))).isTrue();
        assertThat(accessService.canModify(a, principal(2L, Role.USER))).isFalse();
        assertThat(accessService.canModify(a, null)).isFalse();
    }

    @Test
    @DisplayName("Расшаренный пользователь видит приватную статью, но не может её менять")
    void sharedUserCanViewButNotModifyPrivateArticle() {
        AppUserPrincipal owner = principal(1L, Role.USER);
        Article a = article(owner, false);

        User guest = User.create("guest", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(guest, "id", 2L);
        a.shareWith(guest);

        AppUserPrincipal guestPrincipal = principal(2L, Role.USER);
        assertThat(accessService.canView(a, guestPrincipal)).isTrue();
        assertThat(accessService.canModify(a, guestPrincipal)).isFalse();
    }

    @Test
    @DisplayName("После отзыва доступа приватная статья снова недоступна")
    void revokedUserLosesAccess() {
        AppUserPrincipal owner = principal(1L, Role.USER);
        Article a = article(owner, false);

        User guest = User.create("guest", "$2a$10$fakehash", Role.USER);
        ReflectionTestUtils.setField(guest, "id", 2L);
        a.shareWith(guest);
        a.revokeShare(2L);

        assertThat(accessService.canView(a, principal(2L, Role.USER))).isFalse();
    }
}