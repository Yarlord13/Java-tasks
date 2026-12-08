package bot.bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.DefaultBotOptions;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import bot.command.CommandContext;
import bot.config.BotProperties;
import bot.exception.BotException;
import bot.keyboard.KeyboardFactory;

import java.util.Locale;

@Service
public class BoardGameHelperBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(BoardGameHelperBot.class);

    private final String botName;
    private final CommandDispatcher dispatcher;
    private final KeyboardFactory keyboards;

    public BoardGameHelperBot(BotProperties props,
                              CommandDispatcher dispatcher,
                              KeyboardFactory keyboards) {
        super(buildOptions(props), props.getToken());
        this.botName = props.getBotName();
        this.dispatcher = dispatcher;
        this.keyboards = keyboards;
    }

    private static DefaultBotOptions buildOptions(BotProperties props) {
        DefaultBotOptions options = new DefaultBotOptions();
        String host = props.getProxyHost();
        int port = props.getProxyPort();
        if (host != null && !host.isBlank() && port > 0) {
            options.setProxyHost(host);
            options.setProxyPort(port);
            options.setProxyType(parseProxyType(props.getProxyType()));
        }
        return options;
    }

    private static DefaultBotOptions.ProxyType parseProxyType(String value) {
        if (value == null || value.isBlank()) {
            return DefaultBotOptions.ProxyType.HTTP;
        }
        try {
            return DefaultBotOptions.ProxyType.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return DefaultBotOptions.ProxyType.HTTP;
        }
    }

    @Override
    public String getBotUsername() {
        return botName;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleText(update.getMessage());
        } else if (update.hasMessage()) {
            send(update.getMessage().getChatId(), "Я понимаю только текст.");
        }
    }

    private void handleText(Message message) {
        Long chatId = message.getChatId();
        Long userId = message.getFrom().getId();
        String text = message.getText().trim();

        try {
            CommandContext ctx = new CommandContext(userId, chatId, text);
            send(chatId, dispatcher.dispatch(ctx));
        } catch (BotException e) {
            send(chatId, e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error while handling message", e);
            send(chatId, "Что-то пошло не так. Попробуйте позже.");
        }
    }

    private void send(Long chatId, String text) {
        SendMessage response = new SendMessage();
        response.setChatId(chatId.toString());
        response.setText(text);
        response.enableMarkdown(true);
        response.setReplyMarkup(keyboards.mainMenu());
        try {
            execute(response);
        } catch (TelegramApiException e) {
            log.error("Failed to send message to chat {}", chatId, e);
        }
    }
}
