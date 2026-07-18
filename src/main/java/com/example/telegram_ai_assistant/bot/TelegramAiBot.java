package com.example.telegram_ai_assistant.bot;


import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

// ... inside your TelegramAiBot class metadata layer ...
import com.example.telegram_ai_assistant.config.RateLimitConfig;
import com.example.telegram_ai_assistant.entity.ChatMessage;
import com.example.telegram_ai_assistant.entity.User;
import com.example.telegram_ai_assistant.service.AiService;
import com.example.telegram_ai_assistant.service.ChatHistoryService;
import com.example.telegram_ai_assistant.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

@Component
public class TelegramAiBot extends TelegramLongPollingBot {
    private static final Logger log = LoggerFactory.getLogger(TelegramAiBot.class);

    private final String botUsername;
    private final UserService userService;
    private final ChatHistoryService historyService;
    private final AiService aiService;
    private final RateLimitConfig rateLimitConfig;

    public TelegramAiBot(@Value("${telegram.bot.token}") String botToken,
                         @Value("${telegram.bot.username}") String botUsername,
                         UserService userService, ChatHistoryService historyService,
                         AiService aiService, RateLimitConfig rateLimitConfig) {
        super(botToken);
        this.botUsername = botUsername;
        this.userService = userService;
        this.historyService = historyService;
        this.aiService = aiService;
        this.rateLimitConfig = rateLimitConfig;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String rawText = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();
        var tgUser = update.getMessage().getFrom();

        if (!rateLimitConfig.resolveBucket(tgUser.getId()).tryConsume(1)) {
            sendTextMessage(chatId, "⚠️ Rate limit exceeded. Please wait a minute.");
            return;
        }

        User user = userService.registerOrFetchUser(tgUser.getId(), tgUser.getUserName(), tgUser.getFirstName());

        if (rawText.startsWith("/")) {
            handleCommands(rawText, chatId, user);
            return;
        }

        historyService.saveMessage(user, "USER", rawText);
        List<ChatMessage> history = historyService.getContextualHistory(user.getTelegramId());

        String aiReply = aiService.generateResponse("You are a helpful assistant.", rawText, history);
        historyService.saveMessage(user, "ASSISTANT", aiReply);
        sendTextMessage(chatId, aiReply);
    }

    private void handleCommands(String commandStr, Long chatId, User user) {
        String baseCommand = commandStr.split(" ")[0].toLowerCase();
        switch (baseCommand) {
            case "/start" ->
                    sendTextMessage(chatId, "Welcome " + user.getFirstName() + "! Type /help for available options.");
            case "/help" ->
                    sendTextMessage(chatId, "/start, /help, /clear, /history, /summarize, /explain, /code, /roadmap, /quiz, /resume");
            case "/clear" -> {
                historyService.clearHistory(user.getTelegramId());
                sendTextMessage(chatId, "🧹 History cleared.");
            }
            case "/history" -> {
                var history = historyService.getContextualHistory(user.getTelegramId());
                StringBuilder sb = new StringBuilder("📜 History:\n");
                history.forEach(m -> sb.append(m.getRole()).append(": ").append(m.getContent()).append("\n"));
                sendTextMessage(chatId, sb.toString());
            }
            case "/summarize" -> triggerFlow(chatId, user, "Summarize our conversation thread.");
            case "/explain" ->
                    triggerFlow(chatId, user, "Provide a highly detailed structural explanation of the topic discussed.");
            case "/code" -> triggerFlow(chatId, user, "Generate clean code solutions based on our historical context.");
            case "/roadmap" -> triggerFlow(chatId, user, "Synthesize an actionable phase-by-phase roadmap framework.");
            case "/quiz" -> triggerFlow(chatId, user, "Generate 3 relevant quiz questions to test my understanding.");
            case "/resume" ->
                    triggerFlow(chatId, user, "Critique the provided technical concepts and deliver resume upgrade metrics.");
            default -> sendTextMessage(chatId, "❓ Unknown command.");
        }
    }

    private void triggerFlow(Long chatId, User user, String systemDirective) {
        List<ChatMessage> history = historyService.getContextualHistory(user.getTelegramId());
        String response = aiService.generateResponse(systemDirective, "Execute structural context directive.", history);
        sendTextMessage(chatId, response);
    }



    private void sendTextMessage(Long chatId, String body) {
        if (body == null || body.isBlank()) return;

        // 🚀 CRITICAL THRESHOLD: If payload is too long, auto-generate a text file artifact instead!
        if (body.length() > 4000) {
            log.info("📦 Message length exceeds single packet allocation boundary ({} chars). Routing via SendDocument...", body.length());
            sendAsTextFile(chatId, body, "conversation_history.txt");
            return;
        }

        // Standard Message Routing Framework
        SendMessage target = new SendMessage();
        target.setChatId(chatId.toString());
        target.setText(body);
        target.setParseMode("Markdown");

        try {
            execute(target);
        } catch (TelegramApiException e) {
            log.warn("Markdown syntax parsing exception encountered, running unparsed fallback...");
            try {
                SendMessage fallback = new SendMessage();
                fallback.setChatId(chatId.toString());
                fallback.setText(body);
                execute(fallback);
            } catch (TelegramApiException fallbackEx) {
                log.error("Absolute pipeline network transmission error: ", fallbackEx);
            }
        }
    }

    private void sendAsTextFile(Long chatId, String fileContent, String filename) {
        try {
            // Convert string text to byte arrays to avoid writing local files to the disk
            byte[] bytes = fileContent.getBytes(StandardCharsets.UTF_8);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);

            InputFile telegramFile = new InputFile(inputStream, filename);

            SendDocument documentMethod = new SendDocument();
            documentMethod.setChatId(chatId.toString());
            documentMethod.setDocument(telegramFile);
            documentMethod.setCaption("📜 The requested conversation log structure was too large for a chat block, so I wrapped it in a clean document file for you!");

            execute(documentMethod);
        } catch (Exception e) {
            log.error("❌ Failed to compile and stream out the backup attachment matrix: ", e);
            // Dynamic Last-Ditch Fallback: Try sending a hard-cut snippet so the user isn't left hanging
            try {
                SendMessage finalFallback = new SendMessage();
                finalFallback.setChatId(chatId.toString());
                finalFallback.setText(fileContent.substring(0, 2000) + "\n\n⚠️ Error processing complete file output stream.");
                execute(finalFallback);
            } catch (TelegramApiException ex) {
                log.error("Deep root frame channel failure: ", ex);
            }
        }
    }
}