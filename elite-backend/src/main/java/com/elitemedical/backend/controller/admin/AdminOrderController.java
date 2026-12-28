package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {
    private final OrderService orders;
    public AdminOrderController(OrderService orders) { this.orders = orders; }

    @GetMapping
    public String list(@RequestParam(defaultValue="0") int page, Model model) {
        model.addAttribute("orders", orders.page(page));
        model.addAttribute("page", Math.max(0, page));
        return "admin/orders";
    }

    @PostMapping("/{reference}")
    public String update(@PathVariable String reference, @RequestParam String status,
                         RedirectAttributes flash) {
        try {
            orders.transition(reference, status);
            flash.addFlashAttribute("successMessage", "Order updated.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
