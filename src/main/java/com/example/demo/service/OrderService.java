package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    /**
     * Tao don hang tu gio hang
     * @param customerName  ten khach
     * @param phone         so dien thoai
     * @param address       dia chi
     * @param cartItems     danh sach san pham trong gio
     * @return Order da luu
     */
    @Transactional
    public Order createOrder(String customerName, String phone, String address,
                              List<CartItem> cartItems) {

        Order order = new Order();
        order.setCustomerName(customerName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setOrderDate(LocalDateTime.now());

        List<OrderDetail> details = new ArrayList<>();
        long totalAmount = 0;

        for (CartItem item : cartItems) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);

            // Lay product tu database
            Product product = productService.get(item.getProductId());
            detail.setProduct(product);
            detail.setProductName(item.getProductName());
            detail.setPrice(item.getPrice());
            detail.setQuantity(item.getQuantity());
            detail.setSubtotal(item.getPrice() * item.getQuantity());

            details.add(detail);
            totalAmount += detail.getSubtotal();
        }

        order.setTotalAmount(totalAmount);
        order.setOrderDetails(details);

        return orderRepository.save(order);
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
}
