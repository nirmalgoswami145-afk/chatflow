package com.chatflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String name;
    @Column
    private String description;
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(name = "room_members",
        joinColumns = @JoinColumn(name = "room_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id"))
    private List<User> members;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL)
    private List<Message> messages;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    public ChatRoom() {}
    public static ChatRoomBuilder builder() { return new ChatRoomBuilder(); }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<User> getMembers() { return members; }
    public List<Message> getMessages() { return messages; }
    public void setMembers(List<User> members) { this.members = members; }

    public static class ChatRoomBuilder {
        private String name, description;
        private List<User> members;
        public ChatRoomBuilder name(String n) { this.name = n; return this; }
        public ChatRoomBuilder description(String d) { this.description = d; return this; }
        public ChatRoomBuilder members(List<User> m) { this.members = m; return this; }
        public ChatRoom build() {
            ChatRoom r = new ChatRoom();
            r.name = name;
            r.description = description;
            r.members = members;
            return r;
        }
    }
}