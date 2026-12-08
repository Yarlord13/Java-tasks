package bot.config;

import bot.bot.BoardGameHelperBot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

/**
 * Регистрирует бота в Telegram API.
 *
 * <p>telegrambots-spring-boot-starter 6.x подключается через spring.factories,
 * который Spring Boot 3 больше не читает, поэтому регистрация выполняется явно.
 */
@Configuration
public class TelegramBotsConfig {

    @Bean
    public TelegramBotsApi telegramBotsApi(BoardGameHelperBot bot) throws TelegramApiException {
        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(bot);
        return api;
    }
}
