package com.tripnest.controller;

import jakarta.servlet.RequestDispatcher;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class ErrorControllers implements ErrorController {

    @RequestMapping("/error")
    public String error(HttpServletRequest request, Model model) {
        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = 500;
        if (statusCode != null) {
            try { status = Integer.parseInt(statusCode.toString()); } catch (NumberFormatException ignored) { }
        }
        String title = switch (status) {
            case 400 -> "Invalid Request";
            case 403 -> "Access Denied";
            case 404 -> "Page Not Found";
            case 409 -> "Conflict";
            default -> "Something Went Wrong";
        };
        String message = switch (status) {
            case 403 -> "You don't have permission to access this page.";
            case 404 -> "The page or resource you're looking for doesn't exist.";
            case 409 -> "This operation conflicts with the current booking state.";
            default -> "We couldn't complete your request. Please try again.";
        };
        model.addAttribute("status", status);
        model.addAttribute("title", title);
        model.addAttribute("message", message);
        return "error/error";
    }
}
