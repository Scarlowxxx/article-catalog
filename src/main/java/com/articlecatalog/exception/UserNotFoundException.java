package com.articlecatalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String login) {
        super("Пользователь с логином «" + login + "» не найден");
    }
    public UserNotFoundException(Long id) {
        super("Пользователь с идентификатором " + id + " не найден");
    }
}