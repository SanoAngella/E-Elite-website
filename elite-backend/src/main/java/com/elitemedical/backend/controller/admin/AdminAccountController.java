package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.dto.ChangePasswordRequest;
import com.elitemedical.backend.dto.CreateAdminRequest;
import com.elitemedical.backend.service.AdminAccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * Admin panel screens for managing who can log in: creating/deleting admin
 * accounts, and letting the currently logged-in admin change their own
 * password (important since every install starts with the same seeded
 * default password).
 */
@Controller
@RequestMapping("/admin")
public class AdminAccountController {

    private final AdminAccountService adminAccountService;

    public AdminAccountController(AdminAccountService adminAccountService) {
        this.adminAccountService = adminAccountService;
    }

    @GetMapping("/admins")
    public String list(Model model, Principal principal) {
        model.addAttribute("admins", adminAccountService.findAll());
        model.addAttribute("currentUsername", principal.getName());
        return "admin/admins/list";
    }

    @GetMapping("/admins/new")
    public String newForm(Model model) {
        model.addAttribute("createAdminRequest", new CreateAdminRequest());
        return "admin/admins/form";
    }

    @PostMapping("/admins")
    public String create(@Valid @ModelAttribute("createAdminRequest") CreateAdminRequest request,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/admins/form";
        }
        try {
            adminAccountService.create(request);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/admins/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Admin account created.");
        return "redirect:/admin/admins";
    }

    @PostMapping("/admins/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            adminAccountService.delete(id, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Admin account deleted.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/admins";
    }

    @GetMapping("/account/password")
    public String passwordForm(Model model) {
        model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        return "admin/account/password";
    }

    @PostMapping("/account/password")
    public String changePassword(@Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest request,
                                  BindingResult bindingResult,
                                  Principal principal,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/account/password";
        }
        try {
            adminAccountService.changePassword(principal.getName(), request);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/account/password";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Password changed.");
        return "redirect:/admin/dashboard";
    }
}
