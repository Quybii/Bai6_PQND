package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    public void saveProduct(Product product) {
        productRepository.save(product);
    }
    public Product getProductById(int id) {
        return productRepository.findById(id).orElse(null);
    }
    public void deleteProduct(int id) {
        productRepository.deleteById(id);
    }
    public List<Product> GetSearchProducts(String key) {
        return productRepository.findByNameContainingIgnoreCase(key);
    }
    public Page<Product> getProductsByPage(int page, int pageSize, String sortDir, Integer categoryId) {
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by("price").descending()
                : Sort.by("price").ascending();
        PageRequest pageable = PageRequest.of(page, pageSize, sort);
        if (categoryId != null && categoryId > 0) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }
        return productRepository.findAll(pageable);
    }
}