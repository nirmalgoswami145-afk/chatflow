package com.chatflow.controller;

import com.chatflow.model.*;
import com.chatflow.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/rooms")
public class ChatRoomController {
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    public ChatRoomController(ChatRoomRepository chatRoomRepository, UserRepository userRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAllRooms() {
        return ResponseEntity.ok(chatRoomRepository.findAll().stream()
            .map(r -> Map.of(
                "id", r.getId(),
                "name", r.getName(),
                "description", r.getDescription() != null ? r.getDescription() : "",
                "memberCount", r.getMembers() != null ? r.getMembers().size() : 0))
            .toList());
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchRooms(@RequestParam String keyword) {
        return ResponseEntity.ok(chatRoomRepository.searchByName(keyword));
    }

    @GetMapping("/my")
    public ResponseEntity<?> getMyRooms(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        return ResponseEntity.ok(chatRoomRepository.findRoomsByUserId(user.getId()));
    }

    @PostMapping
    public ResponseEntity<?> createRoom(@Valid @RequestBody CreateRoomRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (chatRoomRepository.existsByName(request.name))
            return ResponseEntity.badRequest().body(Map.of("error", "Room name already exists"));
        User creator = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        ChatRoom room = ChatRoom.builder()
                .name(request.name)
                .description(request.description)
                .members(new ArrayList<>(List.of(creator)))
                .build();
        ChatRoom saved = chatRoomRepository.save(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", saved.getId(), "name", saved.getName()));
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<?> joinRoom(@PathVariable Long roomId,
            @AuthenticationPrincipal UserDetails userDetails) {
        ChatRoom room = chatRoomRepository.findById(roomId).orElseThrow();
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        if (room.getMembers().stream().noneMatch(m -> m.getId().equals(user.getId()))) {
            room.getMembers().add(user);
            chatRoomRepository.save(room);
        }
        return ResponseEntity.ok(Map.of("message", "Joined room: " + room.getName()));
    }

    static class CreateRoomRequest {
        @NotBlank public String name;
        public String description;
    }
}