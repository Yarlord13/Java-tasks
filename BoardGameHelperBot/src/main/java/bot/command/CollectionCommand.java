package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.CollectionService;

import java.util.List;

@Component
public class CollectionCommand implements BotCommand {

    private final CollectionService collection;

    public CollectionCommand(CollectionService collection) {
        this.collection = collection;
    }

    @Override
    public String name() { return "/collection"; }

    @Override
    public String description() { return "Моя коллекция"; }

    @Override
    public String execute(CommandContext ctx) {
        List<Game> games = collection.get(ctx.userId());
        if (games.isEmpty()) {
            return "Ваша коллекция пуста. Добавьте игру: /add <название>";
        }
        StringBuilder sb = new StringBuilder("*Ваша коллекция (")
                .append(games.size()).append("):*\n\n");
        for (int i = 0; i < games.size(); i++) {
            Game g = games.get(i);
            sb.append(i + 1).append(". ").append(g.name());
            if (g.year() != null) {
                sb.append(" (").append(g.year()).append(")");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
