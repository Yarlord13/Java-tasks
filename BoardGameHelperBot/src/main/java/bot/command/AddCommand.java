package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.CollectionService;
import bot.service.GameResolverService;

@Component
public class AddCommand implements BotCommand {

    private final GameResolverService resolver;
    private final CollectionService collection;

    public AddCommand(GameResolverService resolver, CollectionService collection) {
        this.resolver = resolver;
        this.collection = collection;
    }

    @Override
    public String name() { return "/add"; }

    @Override
    public String description() { return "Добавить игру: /add <название>"; }

    @Override
    public String execute(CommandContext ctx) {
        String query = ctx.argsText();
        if (query.isBlank()) {
            return "Укажите название игры. Например: /add Каркассон";
        }
        Game game = resolver.resolveUnique(query);
        collection.add(ctx.userId(), game);
        return "✅ Игра «" + game.name() + "» добавлена в коллекцию.";
    }
}
