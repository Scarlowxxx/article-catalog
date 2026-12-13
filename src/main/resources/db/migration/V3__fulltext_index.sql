-- GIN-индекс для полнотекстового поиска по извлечённому тексту статей
CREATE INDEX idx_articles_content_fts
    ON articles USING gin (to_tsvector('russian', coalesce(content_text, '')));