package com.supershop.controller;

import com.supershop.entity.Customer;
import com.supershop.entity.OrderSale;
import com.supershop.entity.Product;
import com.supershop.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService service;

    @PostMapping("/product")
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody Product p) {
        return service.addProduct(p);
    }

    @PostMapping("/customer")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer addCustomer(@Valid @RequestBody Customer c) {
        return service.addCustomer(c);
    }

    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderSale order(@RequestParam Long productId, @RequestParam Long customerId, @RequestParam int qty) {
        return service.createOrder(productId, customerId, qty);
    }

    @GetMapping("/products")
    public List<Product> products() {
        return service.getProducts();
    }

    @GetMapping("/customers")
    public List<Customer> customers() {
        return service.getCustomers();
    }

    @GetMapping("/orders")
    public List<OrderSale> orders() {
        return service.getOrders();
    }
}
