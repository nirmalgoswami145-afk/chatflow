package com.chatflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(unique = true, nullable = false)
    private String email;
    @Column(nullable = false)
    private String password;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @ManyToMany(mappedBy = "members")
    private List<ChatRoom> chatRooms;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    public User() {}
    public static UserBuilder builder() { return new UserBuilder(); }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public void setPassword(String p) { this.password = p; }

    public static class UserBuilder {
        private String username, email, password;
        public UserBuilder username(String u) { this.username = u; return this; }
        public UserBuilder email(String e) { this.email = e; return this; }
        public UserBuilder password(String p) { this.password = p; return this; }
        public User build() {
            User u = new User();
            u.username = username;
            u.email = email;
            u.password = password;
            return u;
        }
    }
}