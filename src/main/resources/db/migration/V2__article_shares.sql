CREATE TABLE article_shares (
    article_id BIGINT NOT NULL REFERENCES articles(id) ON DELETE CASCADE,
    user_id    BIGINT NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
    PRIMARY KEY (article_id, user_id)
);

CREATE INDEX idx_article_shares_user ON article_shares(user_id);