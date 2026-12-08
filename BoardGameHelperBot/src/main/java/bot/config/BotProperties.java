package bot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "telegram")
public class BotProperties {
    private String botName;
    private String token;
    private String proxyType;
    private String proxyHost;
    private int proxyPort;

    public String getBotName() { return botName; }
    public void setBotName(String botName) { this.botName = botName; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getProxyType() { return proxyType; }
    public void setProxyType(String proxyType) { this.proxyType = proxyType; }

    public String getProxyHost() { return proxyHost; }
    public void setProxyHost(String proxyHost) { this.proxyHost = proxyHost; }

    public int getProxyPort() { return proxyPort; }
    public void setProxyPort(int proxyPort) { this.proxyPort = proxyPort; }
}
