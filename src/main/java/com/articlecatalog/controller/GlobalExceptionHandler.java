package com.articlecatalog.controller;

import com.articlecatalog.exception.ArticleNotFoundException;
import com.articlecatalog.exception.FileStorageException;
import com.articlecatalog.exception.InvalidFileException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.articlecatalog.exception.UserNotFoundException;
import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.security.SecurityUtils;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ArticleNotFoundException.class)
    public String handleNotFound(ArticleNotFoundException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.NOT_FOUND, "Статья не найдена", e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.FORBIDDEN, "Доступ запрещён", e.getMessage());
    }

    @ExceptionHandler(InvalidFileException.class)
    public String handleInvalidFile(InvalidFileException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.BAD_REQUEST, "Некорректный файл", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.BAD_REQUEST, "Некорректные данные", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleTypeMismatch(MethodArgumentTypeMismatchException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.BAD_REQUEST, "Некорректный запрос",
                "Неверный формат параметра «" + e.getName() + "»");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResource(NoResourceFoundException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.NOT_FOUND, "Страница не найдена",
                "Запрошенный адрес не существует");
    }

    @ExceptionHandler(FileStorageException.class)
    public String handleStorage(FileStorageException e, Model model, HttpServletResponse response) {
        log.error("Ошибка файлового хранилища", e);
        return error(model, response, HttpStatus.INTERNAL_SERVER_ERROR,
                "Ошибка работы с файлом", e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUpload(MaxUploadSizeExceededException e, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage",
                "Файл слишком большой. Максимальный размер — 30 МБ.");
        return "redirect:/articles/new";
    }

    @ExceptionHandler(Exception.class)
    public String handleOther(Exception e, Model model, HttpServletResponse response) {
        log.error("Непредвиденная ошибка", e);
        return error(model, response, HttpStatus.INTERNAL_SERVER_ERROR,
                "Внутренняя ошибка", "Не удалось выполнить операцию. Попробуйте ещё раз.");
    }

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException e, Model model, HttpServletResponse response) {
        return error(model, response, HttpStatus.NOT_FOUND, "Пользователь не найден", e.getMessage());
    }

    private String error(Model model, HttpServletResponse response,
                         HttpStatus status, String title, String message) {
        response.setStatus(status.value());
        model.addAttribute("status", status.value());
        model.addAttribute("error", title);
        model.addAttribute("message", message);

        // @ModelAttribute из CurrentUserAdvice сюда не попадает — добавляем вручную
        AppUserPrincipal principal = SecurityUtils.currentUser();
        if (principal != null) {
            model.addAttribute("currentUser", principal);
        }
        return "error";
    }
}