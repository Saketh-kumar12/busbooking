package com.tripnest.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminTestController {
    @GetMapping("/admin/test")
    public String test() { return "admin/dashboard"; }
}
