package com.articlecatalog.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "articles")
public class Article {

    public static final int MIN_YEAR = 1500;
    public static final int TEXT_MAX_LENGTH = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Владелец статьи. Назначается один раз при создании и не меняется. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "title", nullable = false, length = TEXT_MAX_LENGTH)
    private String title;

    @Column(name = "authors", nullable = false, length = TEXT_MAX_LENGTH)
    private String authors;

    @Column(name = "publication_year", nullable = false)
    private int publicationYear;

    @Column(name = "keywords", nullable = false, length = TEXT_MAX_LENGTH)
    private String keywords;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "stored_file_name", nullable = false, unique = true, length = 64)
    private String storedFileName;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(name = "is_public", nullable = false)
    private boolean isPublic;

    @Column(name = "content_text")
    private String contentText;

    /** Пользователи, которым владелец открыл доступ к приватной статье. */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "article_shares",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> sharedWith = new LinkedHashSet<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Требуется Hibernate. */
    protected Article() {
    }

    public static Article create(User owner,
                                 String title,
                                 String authors,
                                 int publicationYear,
                                 String keywords,
                                 String originalFileName,
                                 String storedFileName,
                                 long fileSize) {
        if (owner == null) {
            throw new IllegalArgumentException("Статья должна иметь владельца");
        }
        validateMetadata(title, authors, publicationYear, keywords);
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new IllegalArgumentException("Не указано имя загруженного файла");
        }
        if (storedFileName == null || storedFileName.isBlank()) {
            throw new IllegalArgumentException("Не указано имя файла на сервере");
        }
        if (fileSize <= 0) {
            throw new IllegalArgumentException("Файл статьи пуст");
        }

        Article article = new Article();
        article.owner = owner;
        article.title = title.trim();
        article.authors = authors.trim();
        article.publicationYear = publicationYear;
        article.keywords = keywords.trim();
        article.originalFileName = originalFileName.trim();
        article.storedFileName = storedFileName.trim();
        article.fileSize = fileSize;
        article.isPublic = true;
        article.createdAt = LocalDateTime.now();
        return article;
    }

    /** Верхняя граница года публикации: текущий год + 1. */
    public static int maxYear() {
        return Year.now().getValue() + 1;
    }

    /** Изменение библиографических метаданных (п. 3.4 ТЗ). PDF не заменяется. */
    public void updateMetadata(String title, String authors, int publicationYear, String keywords) {
        validateMetadata(title, authors, publicationYear, keywords);
        this.title = title.trim();
        this.authors = authors.trim();
        this.publicationYear = publicationYear;
        this.keywords = keywords.trim();
        this.updatedAt = LocalDateTime.now();
    }

    private static void validateMetadata(String title, String authors, int publicationYear, String keywords) {
        requireText(title, "Название статьи");
        requireText(authors, "Авторы");
        requireText(keywords, "Ключевые слова");
        if (publicationYear < MIN_YEAR || publicationYear > maxYear()) {
            throw new IllegalArgumentException(
                    "Год публикации должен быть в диапазоне " + MIN_YEAR + "–" + maxYear());
        }
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " — обязательное поле");
        }
        if (value.trim().length() > TEXT_MAX_LENGTH) {
            throw new IllegalArgumentException(fieldName + ": не более " + TEXT_MAX_LENGTH + " символов");
        }
    }

    /** Идентификатор владельца (п. 2 ТЗ). */
    public Long getOwnerId() {
        return owner == null ? null : owner.getId();
    }

    public boolean isOwnedBy(Long userId) {
        return userId != null && userId.equals(getOwnerId());
    }

    public Set<User> getSharedWith() {
        return Collections.unmodifiableSet(sharedWith);
    }

    public boolean isSharedWith(Long userId) {
        return userId != null && sharedWith.stream().anyMatch(u -> userId.equals(u.getId()));
    }

    /** Открыть доступ пользователю. Владельцу доступ открывать не нужно. */
    public void shareWith(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("Не указан пользователь для открытия доступа");
        }
        if (isOwnedBy(user.getId())) {
            throw new IllegalArgumentException("Владелец уже имеет полный доступ к статье");
        }
        sharedWith.add(user);
    }

    public void revokeShare(Long userId) {
        if (userId != null) {
            sharedWith.removeIf(u -> userId.equals(u.getId()));
        }
    }
    
    public Long getId() {
        return id;
    }

    public User getOwner() {
        return owner;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthors() {
        return authors;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public String getKeywords() {
        return keywords;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public void setPublic(boolean aPublic) {
        isPublic = aPublic;
    }

    public String getContentText() {
        return contentText;
    }

    public void setContentText(String contentText) {
        this.contentText = contentText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}