package com.articlecatalog;

import com.articlecatalog.repository.ArticleRepository;
import com.articlecatalog.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ArticleCatalogApplication {

    private static final Logger log = LoggerFactory.getLogger(ArticleCatalogApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ArticleCatalogApplication.class, args);
    }

    // ВРЕМЕННАЯ проверка соответствия сущностей и схемы БД. Удалим на шаге 1.3.
    @Bean
    ApplicationRunner databaseSmokeCheck(UserRepository users, ArticleRepository articles) {
        return args -> log.info("Проверка БД: пользователей={}, статей={}",
                users.findAll().size(), articles.findAll().size());
    }
}