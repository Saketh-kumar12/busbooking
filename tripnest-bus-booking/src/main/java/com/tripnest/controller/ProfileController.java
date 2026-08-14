package com.tripnest.controller;

import com.tripnest.entity.User;
import com.tripnest.enums.Gender;
import com.tripnest.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
public class ProfileController {
    private final UserService userService;
    public ProfileController(UserService userService) { this.userService = userService; }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        model.addAttribute("user", userService.getUserByEmail(authentication.getName()));
        model.addAttribute("genders", Gender.values());
        return "profile/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication, @RequestParam String firstName,
                                @RequestParam String lastName, @RequestParam String phone,
                                @RequestParam(required=false) Gender gender,
                                @RequestParam(required=false) LocalDate dateOfBirth,
                                RedirectAttributes ra) {
        try { userService.updateProfile(authentication.getName(), firstName, lastName, phone, gender, dateOfBirth); ra.addFlashAttribute("success", "Profile updated successfully."); }
        catch (IllegalArgumentException ex) { ra.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(Authentication authentication, @RequestParam String currentPassword,
                                 @RequestParam String newPassword, @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        try { userService.changePassword(authentication.getName(), currentPassword, newPassword, confirmPassword); ra.addFlashAttribute("success", "Password changed successfully."); }
        catch (IllegalArgumentException ex) { ra.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/profile";
    }
}
