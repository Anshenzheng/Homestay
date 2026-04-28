package com.homestay.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class BookingRequest {
    
    @NotNull(message = "房型ID不能为空")
    private Long roomId;
    
    @NotNull(message = "入住日期不能为空")
    private LocalDate checkInDate;
    
    @NotNull(message = "离店日期不能为空")
    private LocalDate checkOutDate;
    
    @NotNull(message = "入住人数不能为空")
    private Integer guestCount;
    
    @NotBlank(message = "入住人姓名不能为空")
    private String guestName;
    
    @NotBlank(message = "入住人电话不能为空")
    private String guestPhone;
    
    private String specialRequests;
}
