package com.tripnest.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * HTML error handling for Thymeleaf MVC controllers.
 * REST/API errors are handled separately by GlobalExceptionHandler.
 */
@ControllerAdvice(basePackages = "com.tripnest.controller")
public class MvcExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(ResourceNotFoundException ex, Model model) {
        return error(model, 404, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden(Exception ex, Model model) {
        return error(model, 403, "Access Denied", "You do not have permission to access this resource.");
    }

    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String badRequest(Exception ex, Model model) {
        return error(model, 400, "Invalid Request", ex.getMessage());
    }

    @ExceptionHandler({SeatUnavailableException.class, IllegalStateException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public String conflict(Exception ex, Model model) {
        return error(model, 409, "Operation Not Allowed", ex.getMessage());
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            MethodArgumentNotValidException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String validation(Exception ex, Model model) {
        String message = "Please check the submitted values and try again.";
        if (ex instanceof MissingServletRequestParameterException missing) {
            message = "Required field is missing: " + missing.getParameterName();
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "Invalid value for field: " + mismatch.getName();
        } else if (ex instanceof MethodArgumentNotValidException invalid) {
            message = invalid.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + ": " + e.getDefaultMessage())
                    .collect(Collectors.joining("; "));
        }
        return error(model, 400, "Validation Failed", message);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String serverError(Exception ex, Model model) {
        return error(model, 500, "Something Went Wrong", "We couldn't complete your request. Please try again.");
    }

    private String error(Model model, int status, String title, String message) {
        model.addAttribute("status", status);
        model.addAttribute("title", title);
        model.addAttribute("message", message == null || message.isBlank() ? "Please try again." : message);
        return "error/error";
    }
}
