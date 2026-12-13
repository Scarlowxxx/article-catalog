package com.articlecatalog.repository;

import com.articlecatalog.model.Article;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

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
}