package com.aimani.graphqldemo.controllers;

import com.aimani.graphqldemo.entities.Product;
import com.aimani.graphqldemo.models.CreateProductInput;
import com.aimani.graphqldemo.services.ProductService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import java.util.List;

@Controller
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @QueryMapping
    public List<Product> products() {
        return productService.getAllProducts();
    }
    
    @QueryMapping
    public Product product(@Argument Long id) {
        return productService.getProductById(id);
    }
    
    @QueryMapping
    public List<Product> productsByCategory(@Argument String category) {
        return productService.getProductsByCategory(category);
    }
    
    @MutationMapping
    public Product createProduct(@Argument CreateProductInput input) {
        return productService.createProduct(input);
    }
}
