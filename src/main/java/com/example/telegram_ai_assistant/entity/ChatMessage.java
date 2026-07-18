package com.example.telegram_ai_assistant.entity;

import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import lombok.*;

import java.time.LocalDateTime;

@Node("ChatMessage")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {
    @Id
    @GeneratedValue
    private Long id;
    private String role; // USER or ASSISTANT
    private String content;
    private LocalDateTime createdAt;
}
