package com.chatflow.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(ChatMessageConsumer.class);
    private final SimpMessagingTemplate messagingTemplate;

    public ChatMessageConsumer(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @KafkaListener(topics = "${kafka.topic.chat}", groupId = "${spring.kafka.consumer.group-id}")
    public void consume(ChatMessageEvent event) {
        log.info("Consumed roomId={}", event.getRoomId());
        messagingTemplate.convertAndSend("/topic/room." + event.getRoomId(), event);
    }
}