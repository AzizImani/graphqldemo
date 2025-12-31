package com.aimani.graphqldemo.services;

import com.aimani.graphqldemo.entities.Order;
import com.aimani.graphqldemo.entities.OrderItem;
import com.aimani.graphqldemo.entities.Product;
import com.aimani.graphqldemo.entities.User;
import com.aimani.graphqldemo.models.CreateOrderInput;
import com.aimani.graphqldemo.models.OrderItemInput;
import com.aimani.graphqldemo.repositories.OrderRepository;
import com.aimani.graphqldemo.repositories.ProductRepository;
import com.aimani.graphqldemo.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
    
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
    @Transactional
    public Order createOrder(CreateOrderInput input) {
        User user = userRepository.findById(input.getUserId())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        order.setShippingAddress(input.getShippingAddress());
        order.setPaymentMethod(input.getPaymentMethod());
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        
        for (OrderItemInput itemInput : input.getItems()) {
            Product product = productRepository.findById(itemInput.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
            
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemInput.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            
            BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(itemInput.getQuantity()));
            orderItem.setSubtotal(subtotal);
            
            orderItems.add(orderItem);
            total = total.add(subtotal);
        }
        
        order.setOrderItems(orderItems);
        order.setTotalAmount(total);
        
        return orderRepository.save(order);
    }
}