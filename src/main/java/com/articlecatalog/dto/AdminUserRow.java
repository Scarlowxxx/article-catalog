package com.articlecatalog.dto;

import com.articlecatalog.model.User;

/** Строка таблицы пользователей в админ-панели. */
public record AdminUserRow(User user, long articleCount) {
}