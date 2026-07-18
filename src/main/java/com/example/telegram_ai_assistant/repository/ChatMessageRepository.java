package com.example.telegram_ai_assistant.repository;

import com.example.telegram_ai_assistant.entity.ChatMessage;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends Neo4jRepository<ChatMessage, Long> {

    @Query("MATCH (u:User {telegramId: $telegramId})-[:SENT]->(m:ChatMessage) " +
            "RETURN m ORDER BY m.createdAt DESC LIMIT $limit")
    List<ChatMessage> findRecentMessages(@Param("telegramId") Long telegramId, @Param("limit") int limit);

    @Query("MATCH (u:User {telegramId: $telegramId})-[:SENT]->(m:ChatMessage) DETACH DELETE m")
    void deleteByUserTelegramId(@Param("telegramId") Long telegramId);
}