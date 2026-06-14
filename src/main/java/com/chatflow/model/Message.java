package com.chatflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages", indexes = {
    @Index(name = "idx_messages_room_time", columnList = "room_id, sent_at DESC")
})
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private ChatRoom chatRoom;

    @PrePersist
    protected void onCreate() { sentAt = LocalDateTime.now(); }

    public Message() {}
    public static MessageBuilder builder() { return new MessageBuilder(); }
    public Long getId() { return id; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
    public User getSender() { return sender; }
    public ChatRoom getChatRoom() { return chatRoom; }

    public static class MessageBuilder {
        private String content;
        private User sender;
        private ChatRoom chatRoom;
        public MessageBuilder content(String c) { this.content = c; return this; }
        public MessageBuilder sender(User s) { this.sender = s; return this; }
        public MessageBuilder chatRoom(ChatRoom r) { this.chatRoom = r; return this; }
        public Message build() {
            Message m = new Message();
            m.content = content;
            m.sender = sender;
            m.chatRoom = chatRoom;
            return m;
        }
    }
}