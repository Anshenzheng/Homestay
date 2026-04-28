package com.homestay.repository;

import com.homestay.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    Page<Room> findByHostId(Long hostId, Pageable pageable);
    
    Page<Room> findByStatus(Room.RoomStatus status, Pageable pageable);
    
    @Query("SELECT r FROM Room r WHERE r.status = 'ACTIVE' AND (:city IS NULL OR r.city LIKE %:city%)")
    Page<Room> searchRooms(String city, Pageable pageable);
    
    List<Room> findByHostId(Long hostId);
}
