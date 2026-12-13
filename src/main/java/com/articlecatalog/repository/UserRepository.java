package com.articlecatalog.repository;

import com.articlecatalog.model.Role;
import com.articlecatalog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    List<User> findAllByOrderByIdAsc();

    long countByRole(Role role);
}