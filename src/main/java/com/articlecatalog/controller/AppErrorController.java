package com.articlecatalog.controller;

import com.articlecatalog.security.AppUserPrincipal;
import com.articlecatalog.security.SecurityUtils;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/** Обработка ошибок уровня контейнера (например, 403 из фильтра безопасности). */
@Controller
public class AppErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, HttpServletResponse response, Model model) {
        int status = resolveStatus(request);
        response.setStatus(status);

        model.addAttribute("status", status);
        model.addAttribute("error", title(status));
        model.addAttribute("message", resolveMessage(request, status));

        AppUserPrincipal principal = SecurityUtils.currentUser();
        if (principal != null) {
            model.addAttribute("currentUser", principal);
        }
        return "error";
    }

    private int resolveStatus(HttpServletRequest request) {
        Object value = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        return value instanceof Integer code ? code : 500;
    }

    private String resolveMessage(HttpServletRequest request, int status) {
        Object value = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        if (value instanceof String message && !message.isBlank()) {
            return message;
        }
        return switch (status) {
            case 400 -> "Запрос содержит некорректные данные";
            case 403 -> "У вас нет прав на выполнение этого действия";
            case 404 -> "Запрошенная страница или объект не найдены";
            case 405 -> "Метод запроса не поддерживается для этого адреса";
            default -> "Не удалось выполнить операцию. Попробуйте ещё раз.";
        };
    }

    private String title(int status) {
        return switch (status) {
            case 400 -> "Некорректный запрос";
            case 403 -> "Доступ запрещён";
            case 404 -> "Страница не найдена";
            case 405 -> "Метод не поддерживается";
            default -> "Внутренняя ошибка";
        };
    }
}