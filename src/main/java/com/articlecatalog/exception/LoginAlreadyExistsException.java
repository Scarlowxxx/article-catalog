package com.articlecatalog.exception;

public class LoginAlreadyExistsException extends RuntimeException {
    public LoginAlreadyExistsException(String login) {
        super("Логин «" + login + "» уже занят");
    }
}