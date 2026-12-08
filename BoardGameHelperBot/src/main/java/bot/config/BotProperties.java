package bot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram")
public class BotProperties {
    private String botName;
    private String token;

    public String getBotName() { return botName; }
    public void setBotName(String botName) { this.botName = botName; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}
