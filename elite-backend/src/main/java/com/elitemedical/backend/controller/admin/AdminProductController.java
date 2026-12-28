package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.dto.ProductRequest;
import com.elitemedical.backend.service.CategoryService;
import com.elitemedical.backend.service.ProductService;
import com.elitemedical.backend.service.storage.StorageService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Thymeleaf-rendered CRUD screens for managing the product catalogue.
 * Every action here requires an authenticated admin (enforced by
 * SecurityConfig's /admin/** rule).
 */
@Controller
@RequestMapping("/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final StorageService storageService;

    public AdminProductController(ProductService productService, CategoryService categoryService,
                                   StorageService storageService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.storageService = storageService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll(null));
        return "admin/products/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("productRequest", new ProductRequest());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/products/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("productRequest") ProductRequest productRequest,
                          BindingResult bindingResult,
                          @RequestParam(required = false) MultipartFile imageFile,
                          @RequestParam(required = false) MultipartFile specSheetFile,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("isEdit", false);
            return "admin/products/form";
        }
        applyUploads(productRequest, imageFile, specSheetFile);
        productService.create(productRequest);
        redirectAttributes.addFlashAttribute("successMessage", "Product created.");
        return "redirect:/admin/products";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("productRequest", ProductRequest.fromEntity(productService.findById(id)));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", true);
        model.addAttribute("productId", id);
        return "admin/products/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                          @Valid @ModelAttribute("productRequest") ProductRequest productRequest,
                          BindingResult bindingResult,
                          @RequestParam(required = false) MultipartFile imageFile,
                          @RequestParam(required = false) MultipartFile specSheetFile,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("isEdit", true);
            model.addAttribute("productId", id);
            return "admin/products/form";
        }
        applyUploads(productRequest, imageFile, specSheetFile);
        productService.update(id, productRequest);
        redirectAttributes.addFlashAttribute("successMessage", "Product updated.");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Product deleted.");
        return "redirect:/admin/products";
    }

    /**
     * If a file was uploaded, it wins over whatever URL was typed into the
     * text field - lets an admin either paste an existing URL or upload a
     * new file directly, without needing two separate forms.
     */
    private void applyUploads(ProductRequest productRequest, MultipartFile imageFile, MultipartFile specSheetFile) {
        if (imageFile != null && !imageFile.isEmpty()) {
            productRequest.setImageUrl(storageService.store(imageFile, "products/images"));
        }
        if (specSheetFile != null && !specSheetFile.isEmpty()) {
            productRequest.setSpecSheetUrl(storageService.store(specSheetFile, "products/spec-sheets"));
        }
    }
}
