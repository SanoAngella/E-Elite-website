package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.dto.CategoryRequest;
import com.elitemedical.backend.service.CategoryService;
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

/**
 * Thymeleaf-rendered CRUD screens for managing product categories.
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());
        model.addAttribute("isEdit", false);
        return "admin/categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("categoryRequest") CategoryRequest categoryRequest,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "admin/categories/form";
        }
        categoryService.create(categoryRequest);
        redirectAttributes.addFlashAttribute("successMessage", "Category created.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("categoryRequest", CategoryRequest.fromEntity(categoryService.findById(id)));
        model.addAttribute("isEdit", true);
        model.addAttribute("categoryId", id);
        return "admin/categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                          @Valid @ModelAttribute("categoryRequest") CategoryRequest categoryRequest,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("categoryId", id);
            return "admin/categories/form";
        }
        categoryService.update(id, categoryRequest);
        redirectAttributes.addFlashAttribute("successMessage", "Category updated.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        categoryService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Category deleted.");
        return "redirect:/admin/categories";
    }
}
