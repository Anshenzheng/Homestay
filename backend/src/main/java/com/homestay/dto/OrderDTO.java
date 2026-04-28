package com.homestay.dto;

import lombok.Data;
import com.homestay.entity.Room;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomDTO {
    private Long id;
    private Long hostId;
    private String hostName;
    private String name;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer maxGuests;
    private Integer bedCount;
    private Integer bathroomCount;
    private Integer area;
    private String floor;
    private String address;
    private String city;
    private List<String> amenities;
    private List<String> images;
    private String mainImage;
    private Room.RoomStatus status;
    private String checkInTime;
    private String checkOutTime;
    private String cancellationPolicy;
}
