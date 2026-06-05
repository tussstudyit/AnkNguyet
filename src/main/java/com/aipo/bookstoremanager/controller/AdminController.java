package com.aipo.bookstoremanager.controller;

import com.aipo.bookstoremanager.model.PaymentMethod;
import com.aipo.bookstoremanager.service.AuditService;
import com.aipo.bookstoremanager.service.BookService;
import com.aipo.bookstoremanager.service.BusinessException;
import com.aipo.bookstoremanager.service.OrderService;
import com.aipo.bookstoremanager.viewmodel.PaymentForm;
import com.aipo.bookstoremanager.viewmodel.PosSaleForm;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final OrderService orderService;
    private final BookService bookService;
    private final AuditService auditService;

    public AdminController(OrderService orderService,
                           BookService bookService,
                           AuditService auditService) {
        this.orderService = orderService;
        this.bookService = bookService;
        this.auditService = auditService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("dashboard", orderService.getDashboard());
        model.addAttribute("recentOrders", orderService.getAdminOrders().stream().limit(10).toList());
        return "admin/dashboard";
    }

    @GetMapping("/orders")
    public String orders(@RequestParam(name = "q", required = false) String q, Model model) {
        model.addAttribute("orders", orderService.getAdminOrders());
        model.addAttribute("query", q == null ? "" : q);
        if (q != null && !q.isBlank()) {
            try {
                model.addAttribute("foundOrder", orderService.findAdminOrder(q));
            } catch (BusinessException exception) {
                model.addAttribute("lookupError", exception.getMessage());
            }
        }
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("order", orderService.getAdminOrder(id));
        model.addAttribute("paymentForm", new PaymentForm());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "admin/order-detail";
    }

    @PostMapping("/orders/{id}/ready")
    public String markReady(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.markReady(id);
            redirectAttributes.addFlashAttribute("success", "Don da san sang de khach den nhan.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/orders/{id}/complete")
    public String complete(@PathVariable("id") Long id,
                           @Valid PaymentForm paymentForm,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error",
                    bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return "redirect:/admin/orders/" + id;
        }
        try {
            orderService.completeReservation(id, paymentForm);
            redirectAttributes.addFlashAttribute("success",
                    "Da thanh toan va hoan tat ban giao sach.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable("id") Long id,
                         @RequestParam(name = "reason", required = false) String reason,
                         RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelByAdmin(id, reason);
            redirectAttributes.addFlashAttribute("success", "Da huy don.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }

    @GetMapping("/pos")
    public String pos(Model model) {
        if (!model.containsAttribute("posSaleForm")) {
            model.addAttribute("posSaleForm", new PosSaleForm());
        }
        model.addAttribute("books", bookService.getAllForAdmin().stream()
                .filter(book -> book.active() && book.availableQuantity() > 0)
                .toList());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "admin/pos";
    }

    @PostMapping("/pos")
    public String posSale(@Valid PosSaleForm posSaleForm,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("books", bookService.getAllForAdmin());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "admin/pos";
        }
        try {
            var order = orderService.createPosSale(posSaleForm);
            redirectAttributes.addFlashAttribute("success",
                    "Ban hang thanh cong. Ma hoa don: " + order.orderCode());
            return "redirect:/admin/orders/" + order.id();
        } catch (BusinessException exception) {
            bindingResult.reject("pos", exception.getMessage());
            model.addAttribute("books", bookService.getAllForAdmin());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "admin/pos";
        }
    }

    @GetMapping("/audit")
    public String audit(Model model) {
        model.addAttribute("logs", auditService.recentLogs());
        return "admin/audit";
    }
}
