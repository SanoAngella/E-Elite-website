package com.elitemedical.backend.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Renders the admin login page. Spring Security itself handles the actual
 * POST of the login form (see SecurityConfig's formLogin configuration) -
 * this controller only needs to show the page.
 */
@Controller
public class AdminAuthController {

    @GetMapping("/")
    public String root() {
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/login")
    public String loginPage() {
        return "admin/login";
    }
}
