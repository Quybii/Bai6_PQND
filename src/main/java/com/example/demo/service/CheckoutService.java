package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.CartItem;
import com.example.demo.model.Order;
import com.example.demo.model.OrderDetail;
import com.example.demo.model.Product;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;

@Service
public class CheckoutService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public Order checkout(List<CartItem> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            return null;
        }

        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());

        long totalAmount = 0;
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getId()).orElse(null);
            if (product == null) {
                continue;
            }

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(item.getPrice());
            detail.setLineTotal(item.getPrice() * item.getQuantity());

            totalAmount += detail.getLineTotal();
            order.getDetails().add(detail);
        }

        if (order.getDetails().isEmpty()) {
            return null;
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }
}
