package com.homestay.service;

import com.homestay.dto.*;
import com.homestay.entity.*;
import com.homestay.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomCalendarRepository roomCalendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    public ApiResponse<PageResult<OrderDTO>> getUserOrders(String status, int page, int size) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders;
        
        if (status != null && !status.isEmpty()) {
            orders = orderRepository.findByUserIdAndStatus(currentUser.getId(), Order.OrderStatus.valueOf(status), pageable);
        } else {
            orders = orderRepository.findByUserId(currentUser.getId(), pageable);
        }
        
        List<OrderDTO> orderDTOs = orders.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        PageResult<OrderDTO> result = new PageResult<>(
            orderDTOs,
            orders.getNumber(),
            orders.getSize(),
            orders.getTotalElements(),
            orders.getTotalPages()
        );
        
        return ApiResponse.success(result);
    }

    public ApiResponse<PageResult<OrderDTO>> getHostOrders(String status, int page, int size) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能查看订单");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders;
        
        if (status != null && !status.isEmpty()) {
            orders = orderRepository.findByHostIdAndStatus(currentUser.getId(), Order.OrderStatus.valueOf(status), pageable);
        } else {
            orders = orderRepository.findByHostId(currentUser.getId(), pageable);
        }
        
        List<OrderDTO> orderDTOs = orders.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        PageResult<OrderDTO> result = new PageResult<>(
            orderDTOs,
            orders.getNumber(),
            orders.getSize(),
            orders.getTotalElements(),
            orders.getTotalPages()
        );
        
        return ApiResponse.success(result);
    }

    public ApiResponse<OrderDTO> getOrderById(Long id) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        if (!order.getUserId().equals(currentUser.getId()) && !order.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("无权查看此订单");
        }
        
        return ApiResponse.success(convertToDTO(order));
    }

    @Transactional
    public ApiResponse<OrderDTO> createOrder(BookingRequest request) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        if (request.getCheckInDate().isBefore(LocalDate.now())) {
            return ApiResponse.error("入住日期不能早于今天");
        }
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            return ApiResponse.error("离店日期必须晚于入住日期");
        }
        
        Optional<Room> roomOpt = roomRepository.findById(request.getRoomId());
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        
        Room room = roomOpt.get();
        if (room.getStatus() != Room.RoomStatus.ACTIVE) {
            return ApiResponse.error("该房型已下架");
        }
        
        if (request.getGuestCount() > room.getMaxGuests()) {
            return ApiResponse.error("入住人数超过房型最大容量");
        }
        
        if (roomCalendarRepository.hasBookedDates(room.getId(), request.getCheckInDate(), request.getCheckOutDate())) {
            return ApiResponse.error("所选日期已有预订");
        }
        
        List<RoomCalendar> calendars = roomCalendarRepository.findByRoomIdAndDateBetween(
            room.getId(), 
            request.getCheckInDate(), 
            request.getCheckOutDate().minusDays(1)
        );
        
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (RoomCalendar cal : calendars) {
            if (!cal.getAvailable() || cal.getBooked()) {
                return ApiResponse.error("所选日期中有不可预订的日期");
            }
            totalPrice = totalPrice.add(cal.getPrice());
        }
        
        if (calendars.isEmpty()) {
            long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
            totalPrice = room.getPrice().multiply(BigDecimal.valueOf(nights));
            
            for (LocalDate date = request.getCheckInDate(); !date.isAfter(request.getCheckOutDate().minusDays(1)); date = date.plusDays(1)) {
                RoomCalendar calendar = new RoomCalendar();
                calendar.setRoomId(room.getId());
                calendar.setDate(date);
                calendar.setPrice(room.getPrice());
                calendar.setAvailable(true);
                calendar.setBooked(false);
                roomCalendarRepository.save(calendar);
            }
        }
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(currentUser.getId());
        order.setHostId(room.getHostId());
        order.setRoomId(room.getId());
        order.setCheckInDate(request.getCheckInDate());
        order.setCheckOutDate(request.getCheckOutDate());
        order.setGuestCount(request.getGuestCount());
        order.setNights((int) ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate()));
        order.setTotalPrice(totalPrice);
        order.setDailyPrice(room.getPrice());
        order.setGuestName(request.getGuestName());
        order.setGuestPhone(request.getGuestPhone());
        order.setSpecialRequests(request.getSpecialRequests());
        order.setStatus(Order.OrderStatus.PENDING);
        
        order = orderRepository.save(order);
        
        createOrderDetails(order, room);
        
        return ApiResponse.success("预订成功", convertToDTO(order));
    }

    @Transactional
    public ApiResponse<OrderDTO> confirmOrder(Long id) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能确认订单");
        }
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        if (!order.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能确认自己的订单");
        }
        
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            return ApiResponse.error("订单状态不正确");
        }
        
        order.setStatus(Order.OrderStatus.CONFIRMED);
        order.setConfirmedAt(LocalDateTime.now());
        order = orderRepository.save(order);
        
        blockCalendarDates(order);
        
        return ApiResponse.success("确认成功", convertToDTO(order));
    }

    @Transactional
    public ApiResponse<OrderDTO> checkInOrder(Long id) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能标记入住");
        }
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        if (!order.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能操作自己的订单");
        }
        
        if (order.getStatus() != Order.OrderStatus.CONFIRMED) {
            return ApiResponse.error("订单状态不正确，需要先确认");
        }
        
        order.setStatus(Order.OrderStatus.CHECKED_IN);
        order.setCheckedInAt(LocalDateTime.now());
        order = orderRepository.save(order);
        
        return ApiResponse.success("已标记入住", convertToDTO(order));
    }

    @Transactional
    public ApiResponse<OrderDTO> completeOrder(Long id) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能标记完成");
        }
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        if (!order.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能操作自己的订单");
        }
        
        if (order.getStatus() != Order.OrderStatus.CHECKED_IN) {
            return ApiResponse.error("订单状态不正确，需要先入住");
        }
        
        order.setStatus(Order.OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        order = orderRepository.save(order);
        
        return ApiResponse.success("订单已完成", convertToDTO(order));
    }

    @Transactional
    public ApiResponse<OrderDTO> cancelOrder(Long id, String reason) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        Optional<Order> orderOpt = orderRepository.findById(id);
        if (orderOpt.isEmpty()) {
            return ApiResponse.error("订单不存在");
        }
        
        Order order = orderOpt.get();
        
        if (!order.getUserId().equals(currentUser.getId()) && !order.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("无权取消此订单");
        }
        
        if (order.getStatus() == Order.OrderStatus.COMPLETED || order.getStatus() == Order.OrderStatus.CANCELLED) {
            return ApiResponse.error("订单无法取消");
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        order.setCancelledBy(order.getUserId().equals(currentUser.getId()) ? Order.CancelledBy.USER : Order.CancelledBy.HOST);
        order.setCancelledAt(LocalDateTime.now());
        order = orderRepository.save(order);
        
        unblockCalendarDates(order);
        
        return ApiResponse.success("订单已取消", convertToDTO(order));
    }

    private String generateOrderNo() {
        return "HS" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    private void createOrderDetails(Order order, Room room) {
        for (LocalDate date = order.getCheckInDate(); !date.isAfter(order.getCheckOutDate().minusDays(1)); date = date.plusDays(1)) {
            Optional<RoomCalendar> calendarOpt = roomCalendarRepository.findByRoomIdAndDate(room.getId(), date);
            
            BigDecimal price = room.getPrice();
            if (calendarOpt.isPresent()) {
                price = calendarOpt.get().getPrice();
            }
            
            OrderDetail detail = new OrderDetail();
            detail.setOrderId(order.getId());
            detail.setDate(date);
            detail.setPrice(price);
            orderDetailRepository.save(detail);
        }
    }

    private void blockCalendarDates(Order order) {
        for (LocalDate date = order.getCheckInDate(); !date.isAfter(order.getCheckOutDate().minusDays(1)); date = date.plusDays(1)) {
            Optional<RoomCalendar> calendarOpt = roomCalendarRepository.findByRoomIdAndDate(order.getRoomId(), date);
            if (calendarOpt.isPresent()) {
                RoomCalendar calendar = calendarOpt.get();
                calendar.setBooked(true);
                calendar.setOrderId(order.getId());
                roomCalendarRepository.save(calendar);
            }
        }
    }

    private void unblockCalendarDates(Order order) {
        for (LocalDate date = order.getCheckInDate(); !date.isAfter(order.getCheckOutDate().minusDays(1)); date = date.plusDays(1)) {
            Optional<RoomCalendar> calendarOpt = roomCalendarRepository.findByRoomIdAndDate(order.getRoomId(), date);
            if (calendarOpt.isPresent()) {
                RoomCalendar calendar = calendarOpt.get();
                calendar.setBooked(false);
                calendar.setOrderId(null);
                roomCalendarRepository.save(calendar);
            }
        }
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setUserId(order.getUserId());
        dto.setHostId(order.getHostId());
        dto.setRoomId(order.getRoomId());
        dto.setCheckInDate(order.getCheckInDate());
        dto.setCheckOutDate(order.getCheckOutDate());
        dto.setGuestCount(order.getGuestCount());
        dto.setNights(order.getNights());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setDailyPrice(order.getDailyPrice());
        dto.setGuestName(order.getGuestName());
        dto.setGuestPhone(order.getGuestPhone());
        dto.setSpecialRequests(order.getSpecialRequests());
        dto.setStatus(order.getStatus().name());
        dto.setCancelReason(order.getCancelReason());
        if (order.getCancelledBy() != null) {
            dto.setCancelledBy(order.getCancelledBy().name());
        }
        dto.setCancelledAt(order.getCancelledAt());
        dto.setConfirmedAt(order.getConfirmedAt());
        dto.setCheckedInAt(order.getCheckedInAt());
        dto.setCompletedAt(order.getCompletedAt());
        dto.setCreatedAt(order.getCreatedAt());
        
        userRepository.findById(order.getUserId()).ifPresent(user -> {
            dto.setUserName(user.getRealName());
        });
        
        roomRepository.findById(order.getRoomId()).ifPresent(room -> {
            dto.setRoomName(room.getName());
            dto.setRoomImage(room.getMainImage());
        });
        
        return dto;
    }
}
