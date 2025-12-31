package com.aimani.graphqldemo.controllers;

import java.util.List;

import com.aimani.graphqldemo.entities.Order;
import com.aimani.graphqldemo.models.CreateOrderInput;
import com.aimani.graphqldemo.services.OrderService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @QueryMapping
    public List<Order> orders() {
        return orderService.getAllOrders();
    }
    
    @QueryMapping
    public Order order(@Argument Long id) {
        return orderService.getOrderById(id);
    }
    
    @QueryMapping
    public List<Order> ordersByUser(@Argument Long userId) {
        return orderService.getOrdersByUserId(userId);
    }
    
    @MutationMapping
    public Order createOrder(@Argument CreateOrderInput input) {
        return orderService.createOrder(input);
    }
}
