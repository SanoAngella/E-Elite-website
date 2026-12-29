package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.config.AdminLogin;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Renders the admin login page. Spring Security itself handles the actual
 * POST of the login form (see SecurityConfig's formLogin configuration) -
 * this controller only needs to show the page.
 */
@Controller
public class AdminAuthController {

    private final AdminLogin login;

    public AdminAuthController(AdminLogin login) {
        this.login = login;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/login")
    public String loginPage(Model model) {
        model.addAttribute("mfa", login.isMfaRequired());
        return "admin/login";
    }
}
