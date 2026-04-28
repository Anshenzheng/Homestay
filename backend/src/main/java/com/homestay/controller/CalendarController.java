package com.homestay.controller;

import com.homestay.dto.*;
import com.homestay.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/calendar")
@CrossOrigin(origins = "*")
public class CalendarController {

    @Autowired
    private RoomCalendarService roomCalendarService;

    @GetMapping("/{roomId}")
    public ApiResponse<List<CalendarDayDTO>> getCalendar(
            @PathVariable Long roomId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return roomCalendarService.getCalendar(roomId, startDate, endDate);
    }

    @GetMapping("/{roomId}/calculate-price")
    public ApiResponse<BigDecimal> calculatePrice(
            @PathVariable Long roomId,
            @RequestParam LocalDate checkInDate,
            @RequestParam LocalDate checkOutDate) {
        return roomCalendarService.calculatePrice(roomId, checkInDate, checkOutDate);
    }

    @PutMapping("/{roomId}/day")
    public ApiResponse<CalendarDayDTO> updateCalendarDay(
            @PathVariable Long roomId,
            @RequestParam LocalDate date,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) BigDecimal price) {
        return roomCalendarService.updateCalendarDay(roomId, date, available, price);
    }

    @PutMapping("/{roomId}/batch")
    public ApiResponse<Void> batchUpdateCalendar(
            @PathVariable Long roomId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) BigDecimal price) {
        return roomCalendarService.batchUpdateCalendar(roomId, startDate, endDate, available, price);
    }
}
