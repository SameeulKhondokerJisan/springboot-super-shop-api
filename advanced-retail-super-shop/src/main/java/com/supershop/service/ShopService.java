package com.supershop.service;

import com.supershop.entity.Customer;
import com.supershop.entity.OrderSale;
import com.supershop.entity.Product;
import com.supershop.exception.InvalidOrderException;
import com.supershop.exception.NotFoundException;
import com.supershop.exception.OutOfStockException;
import com.supershop.repository.CustomerRepository;
import com.supershop.repository.OrderRepository;
import com.supershop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final ProductRepository productRepo;
    private final CustomerRepository customerRepo;
    private final OrderRepository orderRepo;

    public Product addProduct(Product p) {
        // An id in the request body would make save() overwrite that product's price and stock.
        p.setId(null);
        return productRepo.save(p);
    }

    public Customer addCustomer(Customer c) {
        c.setId(null);
        return customerRepo.save(c);
    }

    /** Takes the units out of stock and records the sale in one transaction. */
    @Transactional
    public OrderSale createOrder(Long productId, Long customerId, int qty) {
        if (qty < 1) {
            throw new InvalidOrderException("Quantity must be at least 1");
        }
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product " + productId + " not found"));
        if (!customerRepo.existsById(customerId)) {
            throw new NotFoundException("Customer " + customerId + " not found");
        }
        if (product.getStock() < qty) {
            throw new OutOfStockException(product.getName(), product.getStock(), qty);
        }
        product.setStock(product.getStock() - qty);
        productRepo.save(product);

        OrderSale order = new OrderSale();
        order.setProductId(productId);
        order.setCustomerId(customerId);
        order.setQuantity(qty);
        order.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(qty)));
        order.setCreatedAt(LocalDateTime.now());
        return orderRepo.save(order);
    }

    public List<Product> getProducts() {
        return productRepo.findAll();
    }

    public List<Customer> getCustomers() {
        return customerRepo.findAll();
    }

    public List<OrderSale> getOrders() {
        return orderRepo.findAll();
    }
}
