package com.chatflow.kafka;

import java.time.LocalDateTime;

public class ChatMessageEvent {
    private Long messageId;
    private String content;
    private String senderUsername;
    private Long roomId;
    private String roomName;
    private LocalDateTime sentAt;

    public ChatMessageEvent() {}
    public ChatMessageEvent(Long messageId, String content, String senderUsername,
            Long roomId, String roomName, LocalDateTime sentAt) {
        this.messageId = messageId;
        this.content = content;
        this.senderUsername = senderUsername;
        this.roomId = roomId;
        this.roomName = roomName;
        this.sentAt = sentAt;
    }
    public Long getMessageId() { return messageId; }
    public String getContent() { return content; }
    public String getSenderUsername() { return senderUsername; }
    public Long getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setMessageId(Long v) { this.messageId = v; }
    public void setContent(String v) { this.content = v; }
    public void setSenderUsername(String v) { this.senderUsername = v; }
    public void setRoomId(Long v) { this.roomId = v; }
    public void setRoomName(String v) { this.roomName = v; }
    public void setSentAt(LocalDateTime v) { this.sentAt = v; }
}
