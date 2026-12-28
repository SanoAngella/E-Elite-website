package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.entity.QuoteStatus;
import com.elitemedical.backend.service.QuoteRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin inbox for quote requests submitted by customers: view them all and
 * move each one through NEW -> CONTACTED -> CLOSED as staff work them.
 */
@Controller
@RequestMapping("/admin/quote-requests")
public class AdminQuoteRequestController {

    private final QuoteRequestService quoteRequestService;

    public AdminQuoteRequestController(QuoteRequestService quoteRequestService) {
        this.quoteRequestService = quoteRequestService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("quoteRequests", quoteRequestService.findAll());
        model.addAttribute("statuses", QuoteStatus.values());
        return "admin/quotes/list";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                                @RequestParam QuoteStatus status,
                                RedirectAttributes redirectAttributes) {
        quoteRequestService.updateStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Quote request status updated.");
        return "redirect:/admin/quote-requests";
    }
}
