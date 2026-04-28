package com.homestay.controller;

import com.homestay.dto.*;
import com.homestay.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "*")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping
    public ApiResponse<PageResult<RoomDTO>> getPublicRooms(
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return roomService.getPublicRooms(city, page, size);
    }

    @GetMapping("/{id}")
    public ApiResponse<RoomDTO> getRoomById(@PathVariable Long id) {
        return roomService.getRoomById(id);
    }

    @GetMapping("/my")
    public ApiResponse<PageResult<RoomDTO>> getMyRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return roomService.getMyRooms(page, size);
    }

    @PostMapping
    public ApiResponse<RoomDTO> createRoom(@Valid @RequestBody RoomRequest request) {
        return roomService.createRoom(request);
    }

    @PutMapping("/{id}")
    public ApiResponse<RoomDTO> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return roomService.updateRoom(id, request);
    }

    @PutMapping("/{id}/toggle-status")
    public ApiResponse<Void> toggleRoomStatus(@PathVariable Long id) {
        return roomService.toggleRoomStatus(id);
    }
}
