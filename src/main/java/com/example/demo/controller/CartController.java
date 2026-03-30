package com.example.demo.controller;

import com.example.demo.model.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    /**
     * CÂU 6: Trang giỏ hàng - hiển thị danh sách sản phẩm đã chọn
     * Hiển thị: tên, giá, số lượng, tổng tiền
     */
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);

        long totalAmount = cart.stream()
                .mapToLong(CartItem::getSubtotal)
                .sum();

        model.addAttribute("cartItems", cart);
        model.addAttribute("totalAmount", totalAmount);
        model.addAttribute("cartCount", cart.stream().mapToInt(CartItem::getQuantity).sum());

        return "cart/cart";
    }

    /**
     * Cap nhat so luong san pham trong gio hang
     */
    @PostMapping("/update")
    public String updateCart(
            @RequestParam("productId") Long productId,
            @RequestParam("quantity") int quantity,
            HttpSession session
    ) {
        List<CartItem> cart = getCart(session);

        for (CartItem item : cart) {
            if (item.getProductId().equals(productId)) {
                if (quantity <= 0) {
                    cart.remove(item);
                } else {
                    item.setQuantity(quantity);
                }
                break;
            }
        }

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    /**
     * Xoa san pham khoi gio hang
     */
    @GetMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getProductId().equals(productId));
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    /**
     * Xoa toan bo gio hang
     */
    @GetMapping("/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
