package ru.ithub.shoerecommender.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.service.*;

import java.util.List;

@Controller
@RequestMapping("/catalog")
@RequiredArgsConstructor
public class ShoeController {

    private static final Logger log = LoggerFactory.getLogger(ShoeController.class);

    private final ShoeService shoeService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final RatingService ratingService;
    private final FavoriteService favoriteService;
    private final ViewHistoryService viewHistoryService;
    private final RecommendationService recommendationService;
    private final UserService userService;

    @GetMapping
    public String catalog(@RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) Long brandId,
                          @RequestParam(required = false) Gender gender,
                          @RequestParam(required = false) String season,
                          Model model) {
        if (season != null && season.isBlank()) {
            season = null;
        }
        List<Shoe> shoes = shoeService.findFiltered(categoryId, brandId, gender, season);

        model.addAttribute("shoes", shoes);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedBrandId", brandId);
        model.addAttribute("selectedGender", gender);
        model.addAttribute("selectedSeason", season);

        return "catalog";
    }

    @GetMapping("/{id}")
    public String shoeDetail(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails,
                             Model model) {
        Shoe shoe = shoeService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена: id=" + id));

        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        viewHistoryService.recordView(user, shoe);

        model.addAttribute("shoe", shoe);
        model.addAttribute("ratings", ratingService.getRatingsByShoe(shoe));
        model.addAttribute("averageRating", ratingService.getAverageRating(id));
        model.addAttribute("ratingsCount", ratingService.getRatingsCount(id));
        model.addAttribute("hasRated", ratingService.hasUserRated(user, shoe));
        model.addAttribute("isFavorite", favoriteService.isFavorite(user, shoe));
        model.addAttribute("similarShoes", recommendationService.getSimilarShoes(id, 4));

        return "shoe-detail";
    }

    @PostMapping("/{id}/rate")
    public String rateShoe(@PathVariable Long id,
                           @RequestParam Integer stars,
                           @RequestParam(required = false) String comment,
                           @AuthenticationPrincipal UserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        Shoe shoe = shoeService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена"));

        try {
            ratingService.rateShoe(user, shoe, stars, comment);
            redirectAttributes.addFlashAttribute("success", "Спасибо за оценку!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/catalog/" + id;
    }
}
