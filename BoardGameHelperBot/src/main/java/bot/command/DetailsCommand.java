package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.GameResolverService;

@Component
public class DetailsCommand implements BotCommand {

    private final GameResolverService resolver;

    public DetailsCommand(GameResolverService resolver) {
        this.resolver = resolver;
    }

    @Override
    public String name() { return "/details"; }

    @Override
    public String description() { return "Детали игры: /details <название>"; }

    @Override
    public String execute(CommandContext ctx) {
        String query = ctx.argsText();
        if (query.isBlank()) {
            return "Укажите название игры. Например: /details Каркассон";
        }
        Game game = resolver.resolveUnique(query);
        return game.detailedInfo();
    }
}
