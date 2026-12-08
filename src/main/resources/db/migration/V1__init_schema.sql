CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    login         VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE articles (
    id                 BIGSERIAL    PRIMARY KEY,
    owner_id           BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title              VARCHAR(500) NOT NULL,
    authors            VARCHAR(500) NOT NULL,
    publication_year   INTEGER      NOT NULL,
    keywords           VARCHAR(500) NOT NULL,
    original_file_name VARCHAR(255) NOT NULL,
    stored_file_name   VARCHAR(64)  NOT NULL UNIQUE,
    file_size          BIGINT       NOT NULL,
    is_public          BOOLEAN      NOT NULL DEFAULT TRUE,
    content_text       TEXT,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP,
    CONSTRAINT chk_article_year CHECK (publication_year BETWEEN 1500 AND 2100)
);

CREATE INDEX idx_articles_owner ON articles(owner_id);
CREATE INDEX idx_articles_year  ON articles(publication_year);