package com.homestay.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private Long id;
    private String orderNo;
    private Long userId;
    private String userName;
    private Long hostId;
    private Long roomId;
    private String roomName;
    private String roomImage;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer guestCount;
    private Integer nights;
    private BigDecimal totalPrice;
    private BigDecimal dailyPrice;
    private String guestName;
    private String guestPhone;
    private String specialRequests;
    private String status;
    private String cancelReason;
    private String cancelledBy;
    private LocalDateTime cancelledAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime checkedInAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
