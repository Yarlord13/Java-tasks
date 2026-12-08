package bot.bot;

import org.springframework.stereotype.Component;
import bot.command.BotCommand;
import bot.command.CommandContext;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CommandDispatcher {

    private final Map<String, BotCommand> commands;

    public CommandDispatcher(List<BotCommand> commandList) {
        this.commands = commandList.stream()
                .collect(Collectors.toMap(BotCommand::name, Function.identity()));
    }

    public String dispatch(CommandContext ctx) {
        String commandName = extractCommandName(ctx.text());
        BotCommand command = commands.get(commandName);
        if (command == null) {
            return "Неизвестная команда. Введите /help, чтобы увидеть список команд.";
        }
        return command.execute(ctx);
    }

    private String extractCommandName(String text) {
        if (!text.startsWith("/")) {
            return "";
        }
        int space = text.indexOf(' ');
        String raw = space == -1 ? text : text.substring(0, space);
        int at = raw.indexOf('@');
        if (at > 0) {
            raw = raw.substring(0, at);
        }
        return raw.toLowerCase(Locale.ROOT);
    }
}
