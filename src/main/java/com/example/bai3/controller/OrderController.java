package com.example.bai3.controller;

import com.example.bai3.dto.OrderRequest;
import com.example.bai3.entity.Order;
import com.example.bai3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    // Chỉ CUSTOMER mới được đặt hàng
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public String createOrder(@RequestBody OrderRequest request, Authentication authentication) {
        Order order = new Order();
        order.setUsername(authentication.getName());
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus("PENDING");
        // Giả lập tính tiền nhanh (Thực tế sẽ join với bảng Product)
        order.setTotalMoney(request.getQuantity() * 50000.0);
        orderRepository.save(order);
        return "Đặt hàng thành công!";
    }

    // Chỉ CUSTOMER mới được xem lịch sử đơn của mình
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Order> getMyOrders(Authentication authentication) {
        return orderRepository.findByUsername(authentication.getName());
    }

    // Chỉ STAFF và ADMIN mới được xem tất cả đơn
    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Chỉ STAFF mới được cập nhật trạng thái
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('STAFF')")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));
        order.setStatus(status);
        orderRepository.save(order);
        return "Cập nhật trạng thái thành công!";
    }
}