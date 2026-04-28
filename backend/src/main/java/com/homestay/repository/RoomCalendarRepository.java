package com.homestay.repository;

import com.homestay.entity.RoomCalendar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomCalendarRepository extends JpaRepository<RoomCalendar, Long> {
    
    Optional<RoomCalendar> findByRoomIdAndDate(Long roomId, LocalDate date);
    
    List<RoomCalendar> findByRoomIdAndDateBetween(Long roomId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT c FROM RoomCalendar c WHERE c.roomId = :roomId AND c.date >= :startDate AND c.date <= :endDate ORDER BY c.date")
    List<RoomCalendar> findByRoomIdAndDateRange(Long roomId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT c FROM RoomCalendar c WHERE c.roomId = :roomId AND c.date >= :date AND c.available = true ORDER BY c.date")
    List<RoomCalendar> findAvailableDatesFrom(Long roomId, LocalDate date);
    
    @Query("SELECT COUNT(c) > 0 FROM RoomCalendar c WHERE c.roomId = :roomId AND c.date BETWEEN :checkIn AND :checkOut AND (c.available = false OR c.booked = true)")
    boolean hasBookedDates(Long roomId, LocalDate checkIn, LocalDate checkOut);
}
