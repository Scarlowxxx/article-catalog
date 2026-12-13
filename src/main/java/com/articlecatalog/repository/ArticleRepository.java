package com.articlecatalog.repository;

import com.articlecatalog.model.Article;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository
        extends JpaRepository<Article, Long>, JpaSpecificationExecutor<Article> {

    @EntityGraph(attributePaths = "owner")
    List<Article> findAllByOrderByIdDesc();

    /** Владелец и список доступов подгружаются сразу — они нужны на странице статьи. */
    @EntityGraph(attributePaths = {"owner", "sharedWith"})
    Optional<Article> findWithOwnerById(Long id);

    @EntityGraph(attributePaths = "owner")
    List<Article> findByOwner_IdOrderByIdDesc(Long ownerId);

    long countByOwner_Id(Long ownerId);

    @Override
    @EntityGraph(attributePaths = "owner")
    List<Article> findAll(Specification<Article> spec, Sort sort);

    /**
     * Идентификаторы статей, чей полный текст совпадает с запросом.
     * Полнотекстовый поиск средствами PostgreSQL (russian-конфигурация).
     */
    @Query(value = """
            SELECT a.id
            FROM articles a
            WHERE to_tsvector('russian', coalesce(a.content_text, ''))
                  @@ plainto_tsquery('russian', :q)
            """, nativeQuery = true)
    List<Long> findIdsByFullText(@Param("q") String query);

    /** Количество статей заданного режима видимости. */
    @Query("select count(a) from Article a where a.isPublic = :isPublic")
    long countByVisibility(@Param("isPublic") boolean isPublic);

    /** Сколько статей у каждого владельца: [ownerId, count]. Одним запросом, без N+1. */
    @Query("select a.owner.id, count(a) from Article a group by a.owner.id")
    List<Object[]> countGroupedByOwner();
}