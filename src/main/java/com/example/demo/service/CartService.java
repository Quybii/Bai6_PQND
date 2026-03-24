package com.example.demo.service;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.demo.model.CartItem;
import org.springframework.web.context.annotation.SessionScope;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.demo.repository.ProductRepository;
import com.example.demo.model.Product;
@Service
@SessionScope
public class CartService {
    private List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return items;
    }
    public long getTotal() {
        return items.stream()
                .mapToLong(item -> item.getPrice() * item.getQuantity())
                .sum();
    }
    @Autowired
    ProductRepository productRepository;

    public void addToCart(int productId) {
        // Tìm sản phẩm từ database
        Product findProduct = productRepository.findById(productId).orElse(null);
        if (findProduct == null) {
            return; // Không tìm thấy sản phẩm
        }

        // Kiểm tra sản phẩm đã có trong giỏ chưa
        // đã có -> tăng số lượng
        // ngược lại: thêm mới với quantity = 1.
        items.stream().filter(item -> item.getId() != null && item.getId().longValue() == findProduct.getId())
            .findFirst().ifPresentOrElse(
                item -> item.setQuantity(item.getQuantity() + 1),
                () -> {
                    CartItem newItem = new CartItem();
                    newItem.setId(productId);
                    newItem.setName(findProduct.getName());
                    newItem.setImage(findProduct.getImage());
                    newItem.setPrice(findProduct.getPrice());
                    newItem.setQuantity(1);
                    items.add(newItem);
                }
            );
    }
    public void updateQuantity(int productId, int quantity) {
        final int safeQuantity = Math.max(1, quantity);
        // Tìm sản phẩm trong giỏ hàng để cập nhật số lượng
        items.stream()
            .filter(item -> item.getId() != null && item.getId() == productId)
            .findFirst()
            .ifPresent(item -> item.setQuantity(safeQuantity));
    }

    public void removeFromCart(int productId) {
        items.removeIf(item -> item.getId().equals(productId));
    }

    public void clear() {
        items.clear();
    }

}
