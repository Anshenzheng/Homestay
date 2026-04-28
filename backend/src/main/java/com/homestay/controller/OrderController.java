package com.homestay.controller;

import com.homestay.dto.*;
import com.homestay.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/my")
    public ApiResponse<PageResult<OrderDTO>> getUserOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.getUserOrders(status, page, size);
    }

    @GetMapping("/host")
    public ApiResponse<PageResult<OrderDTO>> getHostOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return orderService.getHostOrders(status, page, size);
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDTO> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @PostMapping
    public ApiResponse<OrderDTO> createOrder(@Valid @RequestBody BookingRequest request) {
        return orderService.createOrder(request);
    }

    @PutMapping("/{id}/confirm")
    public ApiResponse<OrderDTO> confirmOrder(@PathVariable Long id) {
        return orderService.confirmOrder(id);
    }

    @PutMapping("/{id}/check-in")
    public ApiResponse<OrderDTO> checkInOrder(@PathVariable Long id) {
        return orderService.checkInOrder(id);
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<OrderDTO> completeOrder(@PathVariable Long id) {
        return orderService.completeOrder(id);
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<OrderDTO> cancelOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null && body.containsKey("reason") ? body.get("reason") : null;
        return orderService.cancelOrder(id, reason);
    }
}
