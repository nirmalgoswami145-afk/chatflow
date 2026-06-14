package com.chatflow.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ChatMessageProducer {
    private static final Logger log = LoggerFactory.getLogger(ChatMessageProducer.class);
    private final KafkaTemplate<String, ChatMessageEvent> kafkaTemplate;
    private final String chatTopic;

    public ChatMessageProducer(KafkaTemplate<String, ChatMessageEvent> kafkaTemplate,
            @Value("${kafka.topic.chat}") String chatTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.chatTopic = chatTopic;
    }

    public void sendMessage(ChatMessageEvent event) {
        kafkaTemplate.send(chatTopic, String.valueOf(event.getRoomId()), event)
            .whenComplete((result, ex) -> {
                if (ex != null) log.error("Failed: {}", ex.getMessage());
                else log.info("Sent to Kafka roomId={}", event.getRoomId());
            });
    }
}