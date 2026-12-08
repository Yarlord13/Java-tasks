package bot.model;

import java.util.List;

public record Game(
        long id,
        String name,
        Integer year,
        Integer minPlayers,
        Integer maxPlayers,
        Integer playingTime,
        String description,
        List<String> categories
) {
    public static Game fromSearch(long id, String name, Integer year) {
        return new Game(id, name, year, null, null, null, null, List.of());
    }

    public String shortInfo() {
        StringBuilder sb = new StringBuilder(name);
        if (year != null) {
            sb.append(" (").append(year).append(")");
        }
        return sb.append(" — ID: ").append(id).toString();
    }

    public String detailedInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("*").append(name).append("*");
        if (year != null) {
            sb.append(" (").append(year).append(")");
        }
        sb.append("\nID: ").append(id).append("\n");
        if (minPlayers != null && maxPlayers != null) {
            sb.append("Игроков: ").append(minPlayers).append("–").append(maxPlayers).append("\n");
        }
        if (playingTime != null) {
            sb.append("Время партии: ~").append(playingTime).append(" мин\n");
        }
        if (categories != null && !categories.isEmpty()) {
            sb.append("Категории: ").append(String.join(", ", categories)).append("\n");
        }
        if (description != null && !description.isBlank()) {
            String shortText = description.length() > 300
                    ? description.substring(0, 300) + "..."
                    : description;
            sb.append("\n").append(shortText);
        }
        return sb.toString();
    }
}
