package ru.ithub.shoerecommender.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.service.*;

@Controller
@RequiredArgsConstructor
public class WebController {

    private static final Logger log = LoggerFactory.getLogger(WebController.class);

    private final UserService userService;
    private final ViewHistoryService viewHistoryService;
    private final RecommendationService recommendationService;
    private final ShoeService shoeService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Регистрация прошла успешно! Войдите в систему.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            log.warn("Ошибка регистрации: {}", e.getMessage());
            bindingResult.rejectValue("email", "error.user", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/main")
    public String mainPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        model.addAttribute("userName", user.getName());
        model.addAttribute("recommendations", recommendationService.getRecommendations(user, 8));
        model.addAttribute("latestShoes", shoeService.findLatest());
        return "main";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/history")
    public String historyPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        model.addAttribute("history", viewHistoryService.getHistory(user));
        return "history";
    }

    @GetMapping("/")
    public String redirectToMain() {
        return "redirect:/main";
    }
}
