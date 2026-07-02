package com.aipo.bookstoremanager.controller;

import com.aipo.bookstoremanager.service.BusinessException;
import com.aipo.bookstoremanager.service.OrderService;
import com.aipo.bookstoremanager.service.QrCodeService;
import com.aipo.bookstoremanager.viewmodel.OrderViewModel;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.concurrent.TimeUnit;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final QrCodeService qrCodeService;

    public OrderController(OrderService orderService, QrCodeService qrCodeService) {
        this.orderService = orderService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getCurrentUserOrders());
        return "orders/index";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("order", orderService.getCurrentUserOrder(id));
        return "orders/detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelByCurrentUser(id);
            redirectAttributes.addFlashAttribute("success", "Da huy don va giai phong sach.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @GetMapping(value = "/orders/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@PathVariable("id") Long id, Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        OrderViewModel order = admin
                ? orderService.getAdminOrder(id)
                : orderService.getCurrentUserOrder(id);
        if (order.qrToken() == null) {
            throw new BusinessException("Don hang khong co ma QR.");
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePrivate())
                .contentType(MediaType.IMAGE_PNG)
                .body(qrCodeService.generatePng(order.qrToken(), 280));
    }
}
