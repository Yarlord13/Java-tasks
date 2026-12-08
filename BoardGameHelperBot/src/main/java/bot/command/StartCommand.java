package bot.command;

import org.springframework.stereotype.Component;

@Component
public class StartCommand implements BotCommand {

    @Override
    public String name() { return "/start"; }

    @Override
    public String description() { return "Начать работу"; }

    @Override
    public String execute(CommandContext ctx) {
        return """
                Привет! Я помогу найти настольную игру и вести вашу коллекцию.

                Введите /help, чтобы увидеть список команд.
                """;
    }
}
