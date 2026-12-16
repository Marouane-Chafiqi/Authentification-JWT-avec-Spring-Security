package com.example.shop.service;

import com.example.shop.dto.OrderDto;
import com.example.shop.dto.OrderItemDto;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Product;
import com.example.shop.repository.OrderRepository;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public List<OrderDto> findAll() {
        return orderRepo.findAll().stream().map(this::toDto).toList();
    }

    public List<OrderDto> findByUsername(String username) {
        return orderRepo.findByUserUsername(username).stream().map(this::toDto).toList();
    }

    public OrderDto getById(Long id, String username, boolean canReadAll) {
        Order order = find(id);
        // 404 plutôt que 403 : on ne révèle pas l'existence des commandes des autres
        if (!canReadAll && !order.getUser().getUsername().equals(username)) {
            throw new EntityNotFoundException("Order not found: " + id);
        }
        return toDto(order);
    }

    @Transactional
    public OrderDto createOrder(String username, List<Long> productIds) {
        Order order = new Order();
        order.setUser(userRepo.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found")));

        // Un id répété augmente la quantité
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        productIds.forEach(id -> quantities.merge(id, 1, Integer::sum));

        quantities.forEach((productId, quantity) -> {
            Product product = productRepo.findById(productId)
                    .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productId));
            order.getItems().add(new OrderItem(null, product, quantity, order));
        });
        return toDto(orderRepo.save(order));
    }

    @Transactional
    public void delete(Long id) {
        orderRepo.delete(find(id));
    }

    private Order find(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + id));
    }

    private OrderDto toDto(Order o) {
        return new OrderDto(o.getId(), o.getUser().getUsername(), o.getOrderDate(), o.getItems().stream()
                .map(i -> new OrderItemDto(i.getId(), i.getProduct().getId(), i.getQuantity()))
                .toList());
    }
}
