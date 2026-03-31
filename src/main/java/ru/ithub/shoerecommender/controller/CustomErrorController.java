package ru.ithub.shoerecommender.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);

        if (status != null) {
            int statusCode = Integer.parseInt(status.toString());
            if (statusCode == 404) {
                model.addAttribute("message", "Страница не найдена");
                return "error/404";
            }
            if (statusCode == 403) {
                model.addAttribute("message", "Доступ запрещён");
                return "error/403";
            }
        }

        model.addAttribute("message", "Произошла ошибка");
        return "error";
    }
}
