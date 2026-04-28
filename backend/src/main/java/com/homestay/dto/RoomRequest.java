package com.homestay.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomRequest {
    private Long id;
    
    @NotBlank(message = "房型名称不能为空")
    private String name;
    
    private String description;
    
    @NotNull(message = "价格不能为空")
    private BigDecimal price;
    
    private BigDecimal originalPrice;
    
    @NotNull(message = "最大入住人数不能为空")
    private Integer maxGuests;
    
    private Integer bedCount = 1;
    private Integer bathroomCount = 1;
    private Integer area;
    private String floor;
    
    @NotBlank(message = "地址不能为空")
    private String address;
    
    @NotBlank(message = "城市不能为空")
    private String city;
    
    private List<String> amenities;
    private List<String> images;
    private String mainImage;
    private String checkInTime;
    private String checkOutTime;
    private String cancellationPolicy;
}
