package com.example.telegram_ai_assistant.service;

import com.example.telegram_ai_assistant.entity.User;
import com.example.telegram_ai_assistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final Neo4jClient neo4jClient; // Inject the native graph engine client

    @Transactional
    public User registerOrFetchUser(Long telegramId, String username, String firstName) {
        neo4jClient.query(
                        "MERGE (u:User {telegramId: $tgId}) " +
                                "ON CREATE SET u.username = $user, u.firstName = $first, u.createdAt = localdatetime() " + // Changed to localdatetime()
                                "RETURN u"
                )
                .bindAll(Map.of("tgId", telegramId, "user", username != null ? username : "", "first", firstName != null ? firstName : ""))
                .run();

        return userRepository.findByTelegramId(telegramId).orElseThrow();
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}