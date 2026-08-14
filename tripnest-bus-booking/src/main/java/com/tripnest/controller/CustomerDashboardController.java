package com.tripnest.controller;

import com.tripnest.entity.Booking;
import com.tripnest.entity.User;
import com.tripnest.service.BookingService;
import com.tripnest.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerDashboardController {

    private final UserService userService;
    private final BookingService bookingService;

    public CustomerDashboardController(
            UserService userService,
            BookingService bookingService) {

        this.userService = userService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        User user =
                userService.getUserByEmail(
                        authentication.getName()
                );

        Long userId = user.getId();

        // ---------------------------------------------
        // Dashboard statistics
        // ---------------------------------------------

        long totalBookings =
                bookingService.getCustomerBookingCount(
                        userId
                );

        long confirmedBookings =
                bookingService.getConfirmedBookingCount(
                        userId
                );

        // ---------------------------------------------
        // Recent bookings
        // Schedule + Route + Cities already fetched
        // ---------------------------------------------

        List<Booking> recentBookings =
                bookingService.getCustomerBookings(
                        userId
                );

        // ---------------------------------------------
        // Model
        // ---------------------------------------------

        model.addAttribute(
                "user",
                user
        );

        model.addAttribute(
                "totalBookings",
                totalBookings
        );

        model.addAttribute(
                "confirmedBookings",
                confirmedBookings
        );

        model.addAttribute(
                "recentBookings",
                recentBookings
        );

        return "customer/dashboard";
    }
}