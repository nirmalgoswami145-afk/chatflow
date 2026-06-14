package com.chatflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChatflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatflowApplication.class, args);
        System.out.println("\n=== ChatFlow is running! ===");
        System.out.println("http://localhost:8080");
        System.out.println("WebSocket: ws://localhost:8080/ws\n");
    }
}
