package com.chatflow.controller;

import com.chatflow.kafka.ChatMessageEvent;
import com.chatflow.kafka.ChatMessageProducer;
import com.chatflow.model.*;
import com.chatflow.repository.*;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Map;

@Controller
public class MessageController {
    private final MessageRepository messageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;
    private final ChatMessageProducer kafkaProducer;

    public MessageController(MessageRepository messageRepository,
            ChatRoomRepository chatRoomRepository,
            UserRepository userRepository,
            ChatMessageProducer kafkaProducer) {
        this.messageRepository = messageRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
        this.kafkaProducer = kafkaProducer;
    }

    @MessageMapping("/chat.send.{roomId}")
    public void sendMessage(@DestinationVariable Long roomId,
            @Payload SendMessageRequest request, Principal principal) {
        User sender = userRepository.findByUsername(principal.getName()).orElseThrow();
        ChatRoom room = chatRoomRepository.findById(roomId).orElseThrow();
        Message message = Message.builder().content(request.content)
                .sender(sender).chatRoom(room).build();
        Message saved = messageRepository.save(message);
        kafkaProducer.sendMessage(new ChatMessageEvent(
                saved.getId(), saved.getContent(), sender.getUsername(),
                room.getId(), room.getName(), saved.getSentAt()));
    }

    @GetMapping("/api/messages/{roomId}")
    @ResponseBody
    public ResponseEntity<?> getMessageHistory(@PathVariable Long roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (!chatRoomRepository.existsById(roomId)) return ResponseEntity.notFound().build();
        Page<Message> messages = messageRepository.findByRoomIdWithSender(
                roomId, PageRequest.of(page, size));
        return ResponseEntity.ok(Map.of(
            "messages", messages.getContent().stream().map(m -> Map.of(
                "id", m.getId(), "content", m.getContent(),
                "sender", m.getSender().getUsername(),
                "sentAt", m.getSentAt().toString())).toList(),
            "totalPages", messages.getTotalPages()));
    }

    static class SendMessageRequest {
        public String content;
    }
}