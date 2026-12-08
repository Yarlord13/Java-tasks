package bot.command;

import org.springframework.stereotype.Component;
import bot.service.CollectionService;

@Component
public class RemoveCommand implements BotCommand {

    private final CollectionService collection;

    public RemoveCommand(CollectionService collection) {
        this.collection = collection;
    }

    @Override
    public String name() { return "/remove"; }

    @Override
    public String description() { return "Удалить игру: /remove <название>"; }

    @Override
    public String execute(CommandContext ctx) {
        String query = ctx.argsText();
        if (query.isBlank()) {
            return "Укажите название игры. Например: /remove Каркассон";
        }
        collection.removeByName(ctx.userId(), query);
        return "🗑 Игра «" + query + "» удалена из коллекции.";
    }
}
