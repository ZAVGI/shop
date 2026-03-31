package ru.ithub.shoerecommender.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.ithub.shoerecommender.enums.Gender;
import ru.ithub.shoerecommender.enums.UserRole;
import ru.ithub.shoerecommender.model.Shoe;
import ru.ithub.shoerecommender.model.User;
import ru.ithub.shoerecommender.service.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ShoeService shoeService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final UserService userService;
    private final AnalyticsService analyticsService;

    @GetMapping("/shoes")
    public String shoeList(Model model) {
        model.addAttribute("shoes", shoeService.findAll());
        return "admin/shoe-list";
    }

    @GetMapping("/shoes/create")
    public String shoeCreateForm(Model model) {
        model.addAttribute("shoe", new Shoe());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("genders", Gender.values());
        return "admin/shoe-form";
    }

    @PostMapping("/shoes/create")
    public String shoeCreate(@Valid @ModelAttribute("shoe") Shoe shoe,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("brands", brandService.findAll());
            model.addAttribute("genders", Gender.values());
            return "admin/shoe-form";
        }
        shoeService.save(shoe);
        redirectAttributes.addFlashAttribute("success", "Обувь добавлена");
        return "redirect:/admin/shoes";
    }

    @GetMapping("/shoes/edit/{id}")
    public String shoeEditForm(@PathVariable Long id, Model model) {
        Shoe shoe = shoeService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Обувь не найдена"));
        model.addAttribute("shoe", shoe);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.findAll());
        model.addAttribute("genders", Gender.values());
        return "admin/shoe-form";
    }

    @PostMapping("/shoes/edit/{id}")
    public String shoeEdit(@PathVariable Long id,
                           @Valid @ModelAttribute("shoe") Shoe shoe,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("brands", brandService.findAll());
            model.addAttribute("genders", Gender.values());
            return "admin/shoe-form";
        }
        shoeService.update(id, shoe);
        redirectAttributes.addFlashAttribute("success", "Обувь обновлена");
        return "redirect:/admin/shoes";
    }

    @PostMapping("/shoes/delete/{id}")
    public String shoeDelete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        shoeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Обувь удалена");
        return "redirect:/admin/shoes";
    }

    @GetMapping("/users")
    public String userList(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/user-list";
    }

    @GetMapping("/users/edit/{id}")
    public String userEditForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        model.addAttribute("user", user);
        model.addAttribute("roles", UserRole.values());
        return "admin/user-edit";
    }

    @PostMapping("/users/edit/{id}")
    public String userEdit(@PathVariable Long id,
                           @RequestParam UserRole role,
                           RedirectAttributes redirectAttributes) {
        User user = userService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        user.setRole(role);
        userService.save(user);
        redirectAttributes.addFlashAttribute("success", "Роль обновлена");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String userDelete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Пользователь удалён");
        return "redirect:/admin/users";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalShoes", analyticsService.getTotalShoes());
        model.addAttribute("totalUsers", analyticsService.getTotalUsers());
        model.addAttribute("totalRatings", analyticsService.getTotalRatings());
        model.addAttribute("averageRating", analyticsService.getAverageRating());
        model.addAttribute("topRatedShoes", analyticsService.getTopRatedShoes(5));
        model.addAttribute("mostViewedShoes", analyticsService.getMostViewedShoes(5));
        return "admin/dashboard";
    }
}
