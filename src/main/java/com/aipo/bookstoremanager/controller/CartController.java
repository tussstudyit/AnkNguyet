package com.aipo.bookstoremanager.controller;

import com.aipo.bookstoremanager.service.BusinessException;
import com.aipo.bookstoremanager.service.CartService;
import com.aipo.bookstoremanager.service.OrderService;
import com.aipo.bookstoremanager.viewmodel.OrderViewModel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CartController {

    private final CartService cartService;
    private final OrderService orderService;

    public CartController(CartService cartService, OrderService orderService) {
        this.cartService = cartService;
        this.orderService = orderService;
    }

    @GetMapping("/cart")
    public String cart(Model model) {
        model.addAttribute("cart", cartService.getCurrentCart());
        return "cart/index";
    }

    @PostMapping("/cart/add/{bookId}")
    public String add(@PathVariable("bookId") Long bookId,
                      @RequestParam(name = "quantity", defaultValue = "1") int quantity,
                      RedirectAttributes redirectAttributes) {
        try {
            cartService.add(bookId, quantity);
            redirectAttributes.addFlashAttribute("success", "Da them sach vao gio.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/{itemId}/update")
    public String update(@PathVariable("itemId") Long itemId,
                         @RequestParam("quantity") int quantity,
                         RedirectAttributes redirectAttributes) {
        try {
            cartService.update(itemId, quantity);
            redirectAttributes.addFlashAttribute("success", "Da cap nhat gio hang.");
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/{itemId}/remove")
    public String remove(@PathVariable("itemId") Long itemId, RedirectAttributes redirectAttributes) {
        cartService.remove(itemId);
        redirectAttributes.addFlashAttribute("success", "Da xoa sach khoi gio.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/confirm")
    public String confirm(RedirectAttributes redirectAttributes) {
        try {
            OrderViewModel order = orderService.confirmCurrentCart();
            redirectAttributes.addFlashAttribute("success",
                    "Da dat giu sach. Cua hang se chuan bi don cua ban.");
            return "redirect:/orders/" + order.id();
        } catch (BusinessException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/cart";
        }
    }
}
