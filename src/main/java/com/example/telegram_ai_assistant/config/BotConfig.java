package com.example.telegram_ai_assistant.config;

import com.example.telegram_ai_assistant.bot.TelegramAiBot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

@Configuration
public class BotConfig {

    private static final Logger log = LoggerFactory.getLogger(BotConfig.class);

    @Bean
    public TelegramBotsApi telegramBotsApi(TelegramAiBot aiBot) {
        try {
            log.info("🚀 Manually initializing Telegram Long Polling session layer...");
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(aiBot);
            log.info("✅ Telegram Assistant successfully bound to event broker loop!");
            return botsApi;
        } catch (TelegramApiException e) {
            log.error("❌ Critical error manual registering Telegram API instance: ", e);
            throw new RuntimeException(e);
        }
    }
}
