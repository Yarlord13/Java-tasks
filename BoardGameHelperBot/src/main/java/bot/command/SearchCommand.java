package bot.command;

import org.springframework.stereotype.Component;
import bot.model.Game;
import bot.service.BggApiService;

import java.util.List;

@Component
public class SearchCommand implements BotCommand {

    private static final int MAX_RESULTS = 10;

    private final BggApiService bgg;

    public SearchCommand(BggApiService bgg) {
        this.bgg = bgg;
    }

    @Override
    public String name() { return "/search"; }

    @Override
    public String description() { return "Поиск по названию: /search <название>"; }

    @Override
    public String execute(CommandContext ctx) {
        String query = ctx.argsText();
        if (query.isBlank() || query.length() < 2) {
            return "Укажите название для поиска. Например: /search Каркассон";
        }

        List<Game> found = bgg.searchByName(query);
        if (found.isEmpty()) {
            return "По запросу «" + query + "» ничего не найдено.";
        }

        StringBuilder sb = new StringBuilder("Найдено игр: ").append(found.size()).append("\n\n");
        int limit = Math.min(found.size(), MAX_RESULTS);
        for (int i = 0; i < limit; i++) {
            sb.append(i + 1).append(". ").append(found.get(i).shortInfo()).append("\n");
        }
        if (found.size() > limit) {
            sb.append("...и ещё ").append(found.size() - limit).append(". Уточните название.\n");
        }
        sb.append("\nЧтобы посмотреть детали: /details <название>");
        return sb.toString();
    }
}
