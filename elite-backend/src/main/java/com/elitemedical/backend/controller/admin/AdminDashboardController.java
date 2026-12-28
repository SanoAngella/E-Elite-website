package com.elitemedical.backend.controller.admin;

import com.elitemedical.backend.entity.QuoteStatus;
import com.elitemedical.backend.service.CategoryService;
import com.elitemedical.backend.service.ProductService;
import com.elitemedical.backend.service.OrderService;
import com.elitemedical.backend.service.QuoteRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Landing page after admin login: a quick overview of catalogue size and
 * how many quote requests still need attention.
 */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final OrderService orders;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final QuoteRequestService quoteRequestService;

    public AdminDashboardController(OrderService orders, ProductService productService,
                                     CategoryService categoryService,
                                     QuoteRequestService quoteRequestService) {
        this.orders = orders;
        this.productService = productService;
        this.categoryService = categoryService;
        this.quoteRequestService = quoteRequestService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long newQuoteRequests = quoteRequestService.findAll().stream()
                .filter(quoteRequest -> quoteRequest.getStatus() == QuoteStatus.NEW)
                .count();

        model.addAttribute("pendingOrders", orders.pendingCount());
        model.addAttribute("totalProducts", productService.findAll(null).size());
        model.addAttribute("totalCategories", categoryService.findAll().size());
        model.addAttribute("newQuoteRequests", newQuoteRequests);
        return "admin/dashboard";
    }
}
