package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

import com.example.demo.model.Order;
import com.example.demo.service.CartService;
import com.example.demo.service.CheckoutService;

@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartService cartService;
    @Autowired
    private CheckoutService checkoutService;

    @GetMapping
    public String showCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("total", cartService.getTotal());
        return "cart/list";
    }

    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable int id) {
        cartService.addToCart(id);
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam int productId,
                                 @RequestParam int quantity) {
        cartService.updateQuantity(productId, quantity);
        return "redirect:/cart";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable int id) {
        cartService.removeFromCart(id);
        return "redirect:/cart";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clear();
        return "redirect:/cart";
    }

    @PostMapping("/order")
    public String order(RedirectAttributes redirectAttributes) {
        Order placedOrder = checkoutService.checkout(cartService.getItems());
        if (placedOrder != null) {
            redirectAttributes.addFlashAttribute("successMessage", "Dat hang thanh cong!");
            redirectAttributes.addFlashAttribute("orderedItems", placedOrder.getDetails());
            redirectAttributes.addFlashAttribute("orderedTotal", placedOrder.getTotalAmount());
            cartService.clear();
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Gio hang trong hoac san pham khong hop le.");
        }
        return "redirect:/cart";
    }
}