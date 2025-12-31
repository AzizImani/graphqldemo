package com.aimani.graphqldemo.services;

import com.aimani.graphqldemo.entities.Product;
import com.aimani.graphqldemo.models.CreateProductInput;
import com.aimani.graphqldemo.repositories.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    public Product createProduct(CreateProductInput input) {
        Product product = new Product();
        product.setName(input.getName());
        product.setDescription(input.getDescription());
        product.setPrice(input.getPrice());
        product.setStockQuantity(input.getStockQuantity());
        product.setCategory(input.getCategory());
        product.setImageUrl(input.getImageUrl());
        return productRepository.save(product);
    }
}