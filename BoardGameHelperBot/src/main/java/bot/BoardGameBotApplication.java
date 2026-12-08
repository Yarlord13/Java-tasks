package bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import bot.config.BotProperties;

@SpringBootApplication
@EnableConfigurationProperties(BotProperties.class)
public class BoardGameBotApplication {
    public static void main(String[] args) {
        SpringApplication.run(BoardGameBotApplication.class, args);
    }
}
