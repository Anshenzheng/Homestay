package com.homestay.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CalendarDayDTO {
    private LocalDate date;
    private BigDecimal price;
    private Boolean available;
    private Boolean booked;
}
