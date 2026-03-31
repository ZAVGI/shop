package ru.ithub.shoerecommender.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.service.RecommendationService;
import ru.ithub.shoerecommender.service.UserService;

@Controller
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserService userService;

    @GetMapping("/recommendations")
    public String recommendations(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        model.addAttribute("recommendations", recommendationService.getRecommendations(user, 12));
        return "recommendations";
    }
}
