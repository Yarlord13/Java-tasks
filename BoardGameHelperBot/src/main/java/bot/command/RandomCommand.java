package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.BggApiService;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class RandomCommand implements BotCommand {

    private static final List<String> POPULAR = List.of(
            "Carcassonne", "Catan", "Ticket to Ride", "Pandemic",
            "Dixit", "Splendor", "7 Wonders", "Codenames"
    );

    private final BggApiService bgg;

    public RandomCommand(BggApiService bgg) {
        this.bgg = bgg;
    }

    @Override
    public String name() { return "/random"; }

    @Override
    public String description() { return "Случайная игра"; }

    @Override
    public String execute(CommandContext ctx) {
        String pick = POPULAR.get(ThreadLocalRandom.current().nextInt(POPULAR.size()));
        List<Game> found = bgg.searchByName(pick);
        if (found.isEmpty()) {
            return "Не удалось получить случайную игру. Попробуйте позже.";
        }
        Game game = bgg.findById(found.get(0).id()).orElse(found.get(0));
        return "🎲 Случайная игра:\n\n" + game.detailedInfo();
    }
}
