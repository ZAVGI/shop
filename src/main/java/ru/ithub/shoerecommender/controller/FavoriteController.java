package ru.ithub.shoerecommender.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.service.FavoriteService;
import ru.ithub.shoerecommender.service.ShoeService;
import ru.ithub.shoerecommender.service.UserService;

@Controller
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserService userService;
    private final ShoeService shoeService;

    @GetMapping("/favorites")
    public String favoritesPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = getUser(userDetails);
        model.addAttribute("favorites", favoriteService.getFavorites(user));
        return "favorites";
    }

    @PostMapping("/favorites/add/{shoeId}")
    public String addToFavorites(@PathVariable Long shoeId,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        User user = getUser(userDetails);
        Shoe shoe = shoeService.findById(shoeId)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена"));
        favoriteService.addToFavorites(user, shoe);
        redirectAttributes.addFlashAttribute("success", "Добавлено в избранное");
        return "redirect:/catalog/" + shoeId;
    }

    @PostMapping("/favorites/remove/{shoeId}")
    public String removeFromFavorites(@PathVariable Long shoeId,
                                      @AuthenticationPrincipal UserDetails userDetails,
                                      RedirectAttributes redirectAttributes) {
        User user = getUser(userDetails);
        Shoe shoe = shoeService.findById(shoeId)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена"));
        favoriteService.removeFromFavorites(user, shoe);
        redirectAttributes.addFlashAttribute("success", "Удалено из избранного");
        return "redirect:/favorites";
    }

    private User getUser(UserDetails userDetails) {
        return userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }
}
