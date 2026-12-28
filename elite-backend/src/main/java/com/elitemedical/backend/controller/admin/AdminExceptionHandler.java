package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.exception.FileStorageException;
import com.elitemedical.backend.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Turns exceptions raised inside an admin page - a ResourceNotFoundException
 * (e.g. opening an edit link for a product that was since deleted) or a
 * FileStorageException (e.g. an uploaded file of the wrong type) - into a
 * friendly redirect instead of a stack trace. Scoped to this package only,
 * separately from GlobalExceptionHandler which handles the JSON API.
 */
@ControllerAdvice(basePackages = "com.elitemedical.backend.controller.admin")
public class AdminExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/admin/dashboard";
    }

    @ExceptionHandler(org.springframework.dao.OptimisticLockingFailureException.class)
    public String staleProduct(RedirectAttributes attributes) {
        attributes.addFlashAttribute("errorMessage", "Stock or product information changed. Reopen the product and review before saving.");
        return "redirect:/admin/products";
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public String linkedRecord(RedirectAttributes attributes) {
        attributes.addFlashAttribute("errorMessage", "Could not save this change. Check duplicate entries and links to orders, quotes or products.");
        return "redirect:/admin/dashboard";
    }

    @ExceptionHandler(FileStorageException.class)
    public String handleFileStorageError(FileStorageException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/admin/products";
    }
}
