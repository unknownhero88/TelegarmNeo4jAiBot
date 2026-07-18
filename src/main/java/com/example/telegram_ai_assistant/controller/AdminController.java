package com.example.telegram_ai_assistant.controller;

import com.example.telegram_ai_assistant.dto.UserDto;
import com.example.telegram_ai_assistant.service.ChatHistoryService;
import com.example.telegram_ai_assistant.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AdminController {
    private final UserService userService;
    private final ChatHistoryService historyService;

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers().stream()
                .map(u -> new UserDto(u.getTelegramId(), u.getUsername(), u.getFirstName()))
                .collect(Collectors.toList()));
    }

    @DeleteMapping("/chats/{telegramId}")
    public ResponseEntity<Void> clearUserHistory(@PathVariable Long telegramId) {
        historyService.clearHistory(telegramId);
        return ResponseEntity.noContent().build();
    }
}
