package com.example.telegram_ai_assistant.service;

import com.example.telegram_ai_assistant.entity.ChatMessage;
import com.example.telegram_ai_assistant.entity.User;
import com.example.telegram_ai_assistant.repository.ChatMessageRepository;
import com.example.telegram_ai_assistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatHistoryService {
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;
    private final Neo4jClient neo4jClient; // Inject the native driver engine client

    @Value("${bot.settings.history-limit}")
    private int historyLimit;

    public List<ChatMessage> getContextualHistory(Long telegramId) {
        List<ChatMessage> history = messageRepository.findRecentMessages(telegramId, historyLimit);
        Collections.reverse(history);
        return history;
    }

    @Transactional
    public void saveMessage(User user, String role, String content) {
        // 1. Persist the current node via standard repository tracking
        ChatMessage message = ChatMessage.builder()
                .role(role)
                .content(content)
                .createdAt(LocalDateTime.now())
                .build();
        ChatMessage saved = messageRepository.save(message);

        // 2. Establish standard root ownership relationship link
        user.getMessages().add(saved);
        userRepository.save(user);

        // 3. Chain the node sequentially to the previous message node via Cypher
        connectToLastMessage(user.getTelegramId(), saved.getId());
    }

    private void connectToLastMessage(Long telegramId, Long currentMessageId) {
        String cypherQuery =
                // Locate the user and our newly created message node
                "MATCH (u:User {telegramId: $tgId}), (current:ChatMessage) WHERE id(current) = $currId " +

                        // Find the absolute latest message node that belongs to this user but has no outgoing NEXT step
                        "OPTIONAL MATCH (u)-[:SENT]->(last:ChatMessage) " +
                        "WHERE id(last) <> $currId AND NOT (last)-[:NEXT]->() " +
                        "WITH current, last " +
                        "ORDER BY last.createdAt DESC LIMIT 1 " +

                        // If we find a previous thread node, bridge them together: (last)-[:NEXT]->(current)
                        "FOREACH (_ IN CASE WHEN last IS NOT NULL THEN [1] ELSE [] END | " +
                        "  MERGE (last)-[:NEXT]->(current) " +
                        ")";

        neo4jClient.query(cypherQuery)
                .bindAll(Map.of("tgId", telegramId, "currId", currentMessageId))
                .run();
    }

    @Transactional
    public void clearHistory(Long telegramId) {
        messageRepository.deleteByUserTelegramId(telegramId);
    }
}