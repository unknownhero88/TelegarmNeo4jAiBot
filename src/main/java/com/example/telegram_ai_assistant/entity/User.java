package com.example.telegram_ai_assistant.entity;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;
import org.springframework.data.neo4j.core.schema.Relationship;
import lombok.*;

import java.time.LocalDateTime; // 1. Change this import
import java.util.ArrayList;
import java.util.List;

@Node("User")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @Property("telegramId")
    private Long telegramId;
    private String username;

    @Property("first_name")
    private String firstName;

    private LocalDateTime createdAt; // 2. Change this type to LocalDateTime

    @Relationship(type = "SENT", direction = Relationship.Direction.OUTGOING)
    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();
}