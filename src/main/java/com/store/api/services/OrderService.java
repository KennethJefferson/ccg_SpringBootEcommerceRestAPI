package com.store.api.services;

import com.store.api.dtos.OrderDto;
import com.store.api.entities.Order;
import com.store.api.entities.OrderStatus;
import com.store.api.entities.User;
import com.store.api.exceptions.OrderNotFoundException;
import com.store.api.exceptions.UserNotFoundException;
import com.store.api.mappers.OrderMapper;
import com.store.api.repositories.OrderRepository;
import com.store.api.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * OrderService - Service for order retrieval operations.
 *
 * Lesson 79 (Getting Orders): Create order service and controller
 * so users can view their orders.
 *
 * Lesson 80 (Getting a Single Order): Verify order belongs to current
 * user using isPlacedBy method. Uses Information Expert principle.
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final AuthService authService;

    /**
     * Get all orders for the currently authenticated user.
     * Lesson 79: Get current user and find all orders sorted by creation date.
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getMyOrders() {
        User user = authService.getCurrentUserEntity();
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return orders.stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /**
     * Get all orders for a specific user.
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }

        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /**
     * Get a specific order by ID.
     */
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return orderMapper.toDto(order);
    }

    /**
     * Get a specific order by ID, ensuring it belongs to the current user.
     * Lesson 80: Use isPlacedBy method following Information Expert principle.
     */
    @Transactional(readOnly = true)
    public OrderDto getMyOrderById(Long orderId) {
        User currentUser = authService.getCurrentUserEntity();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        // Lesson 80: Ask the order if it was placed by this customer
        if (!order.isPlacedBy(currentUser)) {
            throw new AccessDeniedException("You do not have permission to view this order");
        }

        return orderMapper.toDto(order);
    }

    /**
     * Get orders by status for the current user.
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getMyOrdersByStatus(OrderStatus status) {
        User user = authService.getCurrentUserEntity();
        List<Order> orders = orderRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                user.getId(), status);
        return orders.stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /**
     * Get all orders (admin only).
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /**
     * Get orders by status (admin only).
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByStatus(OrderStatus status) {
        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(status);
        return orders.stream()
                .map(orderMapper::toDto)
                .toList();
    }

    /**
     * Update an order status (admin only).
     */
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.setStatus(newStatus);
        order = orderRepository.save(order);

        return orderMapper.toDto(order);
    }

    /**
     * Get the total count of orders for a user.
     */
    @Transactional(readOnly = true)
    public long getOrderCountByUserId(Long userId) {
        return orderRepository.countByUserId(userId);
    }
}
