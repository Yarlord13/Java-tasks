package bot.exception;

import bot.model.Game;

import java.util.List;

public class AmbiguousGameException extends BotException {

    private final List<Game> candidates;

    public AmbiguousGameException(List<Game> candidates) {
        super(buildMessage(candidates));
        this.candidates = List.copyOf(candidates);
    }

    public List<Game> candidates() { return candidates; }

    private static String buildMessage(List<Game> games) {
        StringBuilder sb = new StringBuilder("Найдено несколько игр. Уточните название:\n\n");
        int limit = Math.min(games.size(), 5);
        for (int i = 0; i < limit; i++) {
            sb.append(i + 1).append(". ").append(games.get(i).shortInfo()).append("\n");
        }
        if (games.size() > limit) {
            sb.append("...и ещё ").append(games.size() - limit).append("\n");
        }
        sb.append("\nНапример: /details ").append(games.get(0).name());
        return sb.toString();
    }
}
