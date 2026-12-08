package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.CollectionService;

import java.util.List;

@Component
public class RecommendCommand implements BotCommand {

    private final CollectionService collection;

    public RecommendCommand(CollectionService collection) {
        this.collection = collection;
    }

    @Override
    public String name() { return "/recommend"; }

    @Override
    public String description() { return "Подобрать игру: /recommend <игроки> <минуты>"; }

    @Override
    public String execute(CommandContext ctx) {
        String[] args = ctx.args();
        if (args.length < 2) {
            return "Формат: /recommend 4 60 — для 4 игроков и партии до 60 минут.";
        }
        int players;
        int minutes;
        try {
            players = Integer.parseInt(args[0]);
            minutes = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            return "Число игроков и время должны быть целыми. Пример: /recommend 4 60";
        }
        if (players < 1 || players > 20) {
            return "Число игроков должно быть от 1 до 20.";
        }
        if (minutes < 5 || minutes > 600) {
            return "Время партии должно быть от 5 до 600 минут.";
        }

        List<Game> suitable = collection.get(ctx.userId()).stream()
                .filter(g -> fits(g, players, minutes))
                .toList();

        if (suitable.isEmpty()) {
            return "В коллекции нет подходящих игр. Добавьте игры или измените параметры.";
        }
        StringBuilder sb = new StringBuilder("Подходящие игры из коллекции:\n\n");
        suitable.forEach(g -> sb.append("• ").append(g.name()).append("\n"));
        return sb.toString();
    }

    private boolean fits(Game g, int players, int minutes) {
        boolean playerFits = (g.minPlayers() == null || g.minPlayers() <= players)
                && (g.maxPlayers() == null || g.maxPlayers() >= players);
        boolean timeFits = g.playingTime() == null || g.playingTime() <= minutes;
        return playerFits && timeFits;
    }
}
