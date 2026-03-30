package com.example.demo.controller;

import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * CÂU 7: Trang checkout - nhap thong tin khach hang
     */
    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        long totalAmount = cart.stream()
                .mapToLong(CartItem::getSubtotal)
                .sum();

        model.addAttribute("cartItems", cart);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("cartCount", cart.stream().mapToInt(CartItem::getQuantity).sum());

        return "order/checkout";
    }

    /**
     * CÂU 7: Xu ly dat hang - tao Order va OrderDetail, tinh tong tien
     */
    @PostMapping("/place")
    public String placeOrder(
            @RequestParam("customerName") String customerName,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            HttpSession session,
            Model model
    ) {
        List<CartItem> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        // Tao don hang
        Order order = orderService.createOrder(customerName, phone, address, cart);

        // Xoa gio hang sau khi dat hang thanh cong
        session.removeAttribute("cart");

        model.addAttribute("order", order);
        return "order/success";
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }
        return cart;
    }
}
