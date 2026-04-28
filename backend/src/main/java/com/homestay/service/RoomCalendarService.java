package com.homestay.service;

import com.homestay.dto.*;
import com.homestay.entity.*;
import com.homestay.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoomCalendarService {

    @Autowired
    private RoomCalendarRepository roomCalendarRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserService userService;

    public ApiResponse<List<CalendarDayDTO>> getCalendar(Long roomId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now();
        }
        if (endDate == null) {
            endDate = startDate.plusMonths(2);
        }
        
        List<RoomCalendar> calendars = roomCalendarRepository.findByRoomIdAndDateBetween(roomId, startDate, endDate);
        
        if (calendars.isEmpty()) {
            Optional<Room> roomOpt = roomRepository.findById(roomId);
            if (roomOpt.isEmpty()) {
                return ApiResponse.error("房型不存在");
            }
            Room room = roomOpt.get();
            
            List<CalendarDayDTO> dtoList = new ArrayList<>();
            for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
                CalendarDayDTO dto = new CalendarDayDTO();
                dto.setDate(date);
                dto.setPrice(room.getPrice());
                dto.setAvailable(true);
                dto.setBooked(false);
                dtoList.add(dto);
            }
            return ApiResponse.success(dtoList);
        }
        
        List<CalendarDayDTO> dtoList = calendars.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        return ApiResponse.success(dtoList);
    }

    public ApiResponse<BigDecimal> calculatePrice(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate.isBefore(LocalDate.now())) {
            return ApiResponse.error("入住日期不能早于今天");
        }
        if (!checkOutDate.isAfter(checkInDate)) {
            return ApiResponse.error("离店日期必须晚于入住日期");
        }
        
        if (roomCalendarRepository.hasBookedDates(roomId, checkInDate, checkOutDate)) {
            return ApiResponse.error("所选日期已有预订");
        }
        
        List<RoomCalendar> calendars = roomCalendarRepository.findByRoomIdAndDateBetween(roomId, checkInDate, checkOutDate.minusDays(1));
        
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (RoomCalendar cal : calendars) {
            if (!cal.getAvailable() || cal.getBooked()) {
                return ApiResponse.error("所选日期中有不可预订的日期");
            }
            totalPrice = totalPrice.add(cal.getPrice());
        }
        
        if (calendars.isEmpty()) {
            Optional<Room> roomOpt = roomRepository.findById(roomId);
            if (roomOpt.isPresent()) {
                Room room = roomOpt.get();
                long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
                totalPrice = room.getPrice().multiply(BigDecimal.valueOf(nights));
            }
        }
        
        return ApiResponse.success(totalPrice);
    }

    @Transactional
    public ApiResponse<CalendarDayDTO> updateCalendarDay(Long roomId, LocalDate date, Boolean available, BigDecimal price) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能管理房态");
        }
        
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        
        Room room = roomOpt.get();
        if (!room.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能管理自己的房型");
        }
        
        Optional<RoomCalendar> calendarOpt = roomCalendarRepository.findByRoomIdAndDate(roomId, date);
        RoomCalendar calendar;
        
        if (calendarOpt.isPresent()) {
            calendar = calendarOpt.get();
        } else {
            calendar = new RoomCalendar();
            calendar.setRoomId(roomId);
            calendar.setDate(date);
            calendar.setPrice(room.getPrice());
            calendar.setAvailable(true);
            calendar.setBooked(false);
        }
        
        if (calendar.getBooked()) {
            return ApiResponse.error("该日期已被预订，无法修改");
        }
        
        if (available != null) {
            calendar.setAvailable(available);
        }
        if (price != null) {
            calendar.setPrice(price);
        }
        
        calendar = roomCalendarRepository.save(calendar);
        return ApiResponse.success(convertToDTO(calendar));
    }

    @Transactional
    public ApiResponse<Void> batchUpdateCalendar(Long roomId, LocalDate startDate, LocalDate endDate, Boolean available, BigDecimal price) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能管理房态");
        }
        
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        
        Room room = roomOpt.get();
        if (!room.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能管理自己的房型");
        }
        
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            Optional<RoomCalendar> calendarOpt = roomCalendarRepository.findByRoomIdAndDate(roomId, date);
            RoomCalendar calendar;
            
            if (calendarOpt.isPresent()) {
                calendar = calendarOpt.get();
                if (calendar.getBooked()) {
                    continue;
                }
            } else {
                calendar = new RoomCalendar();
                calendar.setRoomId(roomId);
                calendar.setDate(date);
                calendar.setPrice(room.getPrice());
                calendar.setAvailable(true);
                calendar.setBooked(false);
            }
            
            if (available != null) {
                calendar.setAvailable(available);
            }
            if (price != null) {
                calendar.setPrice(price);
            }
            
            roomCalendarRepository.save(calendar);
        }
        
        return ApiResponse.success(null);
    }

    private CalendarDayDTO convertToDTO(RoomCalendar calendar) {
        CalendarDayDTO dto = new CalendarDayDTO();
        dto.setDate(calendar.getDate());
        dto.setPrice(calendar.getPrice());
        dto.setAvailable(calendar.getAvailable());
        dto.setBooked(calendar.getBooked());
        return dto;
    }
}
