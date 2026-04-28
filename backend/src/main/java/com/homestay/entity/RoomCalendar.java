package com.homestay.entity;

import javax.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Entity
@Table(name = "rooms")
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "host_id", nullable = false)
    private Long hostId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;
    
    @Column(name = "max_guests", nullable = false)
    private Integer maxGuests = 2;
    
    @Column(name = "bed_count", nullable = false)
    private Integer bedCount = 1;
    
    @Column(name = "bathroom_count", nullable = false)
    private Integer bathroomCount = 1;
    
    private Integer area;
    
    @Column(length = 50)
    private String floor;
    
    @Column(nullable = false, length = 500)
    private String address;
    
    @Column(nullable = false, length = 100)
    private String city;
    
    @Column(columnDefinition = "TEXT")
    private String amenities;
    
    @Column(columnDefinition = "TEXT")
    private String images;
    
    @Column(name = "main_image", length = 500)
    private String mainImage;
    
    @Column(name = "check_in_time")
    private LocalTime checkInTime = LocalTime.of(14, 0);
    
    @Column(name = "check_out_time")
    private LocalTime checkOutTime = LocalTime.of(12, 0);
    
    @Column(name = "cancellation_policy", columnDefinition = "TEXT")
    private String cancellationPolicy;
    
    @Enumerated(EnumType.STRING)
    private RoomStatus status = RoomStatus.ACTIVE;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public enum RoomStatus {
        ACTIVE, INACTIVE, SOLD_OUT
    }
}
