package bot.command;

public interface BotCommand {
    String name();
    String description();
    String execute(CommandContext context);
}
