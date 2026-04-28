package com.homestay.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.homestay.dto.*;
import com.homestay.entity.*;
import com.homestay.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomCalendarRepository roomCalendarRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    public ApiResponse<PageResult<RoomDTO>> getPublicRooms(String city, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Room> rooms;
        
        if (city != null && !city.isEmpty()) {
            rooms = roomRepository.searchRooms(city, pageable);
        } else {
            rooms = roomRepository.findByStatus(Room.RoomStatus.ACTIVE, pageable);
        }
        
        List<RoomDTO> roomDTOs = rooms.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        PageResult<RoomDTO> result = new PageResult<>(
            roomDTOs,
            rooms.getNumber(),
            rooms.getSize(),
            rooms.getTotalElements(),
            rooms.getTotalPages()
        );
        
        return ApiResponse.success(result);
    }

    public ApiResponse<RoomDTO> getRoomById(Long id) {
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        return ApiResponse.success(convertToDTO(roomOpt.get()));
    }

    public ApiResponse<PageResult<RoomDTO>> getMyRooms(int page, int size) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能管理房型");
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Room> rooms = roomRepository.findByHostId(currentUser.getId(), pageable);
        
        List<RoomDTO> roomDTOs = rooms.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        PageResult<RoomDTO> result = new PageResult<>(
            roomDTOs,
            rooms.getNumber(),
            rooms.getSize(),
            rooms.getTotalElements(),
            rooms.getTotalPages()
        );
        
        return ApiResponse.success(result);
    }

    @Transactional
    public ApiResponse<RoomDTO> createRoom(RoomRequest request) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        if (currentUser.getRole() != User.UserRole.HOST) {
            return ApiResponse.error("只有运营人员才能发布房型");
        }
        
        Room room = new Room();
        room.setHostId(currentUser.getId());
        updateRoomFromRequest(room, request);
        room.setStatus(Room.RoomStatus.ACTIVE);
        
        room = roomRepository.save(room);
        
        initializeCalendar(room);
        
        return ApiResponse.success("发布成功", convertToDTO(room));
    }

    @Transactional
    public ApiResponse<RoomDTO> updateRoom(Long id, RoomRequest request) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        
        Room room = roomOpt.get();
        if (!room.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能编辑自己发布的房型");
        }
        
        updateRoomFromRequest(room, request);
        room = roomRepository.save(room);
        
        return ApiResponse.success("更新成功", convertToDTO(room));
    }

    @Transactional
    public ApiResponse<Void> toggleRoomStatus(Long id) {
        User currentUser = userService.getCurrentUserEntity();
        if (currentUser == null) {
            return ApiResponse.error("请先登录");
        }
        
        Optional<Room> roomOpt = roomRepository.findById(id);
        if (roomOpt.isEmpty()) {
            return ApiResponse.error("房型不存在");
        }
        
        Room room = roomOpt.get();
        if (!room.getHostId().equals(currentUser.getId())) {
            return ApiResponse.error("只能操作自己发布的房型");
        }
        
        if (room.getStatus() == Room.RoomStatus.ACTIVE) {
            room.setStatus(Room.RoomStatus.INACTIVE);
        } else if (room.getStatus() == Room.RoomStatus.INACTIVE) {
            room.setStatus(Room.RoomStatus.ACTIVE);
        }
        
        roomRepository.save(room);
        return ApiResponse.success(null);
    }

    private void updateRoomFromRequest(Room room, RoomRequest request) {
        room.setName(request.getName());
        room.setDescription(request.getDescription());
        room.setPrice(request.getPrice());
        room.setOriginalPrice(request.getOriginalPrice());
        room.setMaxGuests(request.getMaxGuests());
        room.setBedCount(request.getBedCount() != null ? request.getBedCount() : 1);
        room.setBathroomCount(request.getBathroomCount() != null ? request.getBathroomCount() : 1);
        room.setArea(request.getArea());
        room.setFloor(request.getFloor());
        room.setAddress(request.getAddress());
        room.setCity(request.getCity());
        
        if (request.getAmenities() != null) {
            try {
                room.setAmenities(objectMapper.writeValueAsString(request.getAmenities()));
            } catch (Exception e) {
                room.setAmenities("[]");
            }
        }
        
        if (request.getImages() != null) {
            try {
                room.setImages(objectMapper.writeValueAsString(request.getImages()));
            } catch (Exception e) {
                room.setImages("[]");
            }
        }
        
        room.setMainImage(request.getMainImage());
        room.setCancellationPolicy(request.getCancellationPolicy());
    }

    private void initializeCalendar(Room room) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusMonths(6);
        
        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            RoomCalendar calendar = new RoomCalendar();
            calendar.setRoomId(room.getId());
            calendar.setDate(date);
            calendar.setPrice(room.getPrice());
            calendar.setAvailable(true);
            calendar.setBooked(false);
            roomCalendarRepository.save(calendar);
        }
    }

    private RoomDTO convertToDTO(Room room) {
        RoomDTO dto = new RoomDTO();
        dto.setId(room.getId());
        dto.setHostId(room.getHostId());
        dto.setName(room.getName());
        dto.setDescription(room.getDescription());
        dto.setPrice(room.getPrice());
        dto.setOriginalPrice(room.getOriginalPrice());
        dto.setMaxGuests(room.getMaxGuests());
        dto.setBedCount(room.getBedCount());
        dto.setBathroomCount(room.getBathroomCount());
        dto.setArea(room.getArea());
        dto.setFloor(room.getFloor());
        dto.setAddress(room.getAddress());
        dto.setCity(room.getCity());
        dto.setMainImage(room.getMainImage());
        dto.setStatus(room.getStatus());
        dto.setCancellationPolicy(room.getCancellationPolicy());
        
        if (room.getCheckInTime() != null) {
            dto.setCheckInTime(room.getCheckInTime().toString());
        }
        if (room.getCheckOutTime() != null) {
            dto.setCheckOutTime(room.getCheckOutTime().toString());
        }
        
        if (room.getAmenities() != null) {
            try {
                dto.setAmenities(objectMapper.readValue(room.getAmenities(), new TypeReference<List<String>>() {}));
            } catch (Exception e) {
                dto.setAmenities(new ArrayList<>());
            }
        } else {
            dto.setAmenities(new ArrayList<>());
        }
        
        if (room.getImages() != null) {
            try {
                dto.setImages(objectMapper.readValue(room.getImages(), new TypeReference<List<String>>() {}));
            } catch (Exception e) {
                dto.setImages(new ArrayList<>());
            }
        } else {
            dto.setImages(new ArrayList<>());
        }
        
        userRepository.findById(room.getHostId()).ifPresent(host -> {
            dto.setHostName(host.getRealName());
        });
        
        return dto;
    }
}
