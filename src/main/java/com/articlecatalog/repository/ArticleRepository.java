package com.articlecatalog.repository;

import com.articlecatalog.model.Article;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ArticleRepository
        extends JpaRepository<Article, Long>, JpaSpecificationExecutor<Article> {

    /** Каталог: все статьи вместе с владельцем, одним запросом. */
    @EntityGraph(attributePaths = "owner")
    List<Article> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = "owner")
    Optional<Article> findWithOwnerById(Long id);

    @EntityGraph(attributePaths = "owner")
    List<Article> findByOwner_IdOrderByIdDesc(Long ownerId);

    long countByOwner_Id(Long ownerId);
}