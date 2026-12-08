package bot.command;

public record CommandContext(Long userId, Long chatId, String text) {

    public String argsText() {
        int space = text.indexOf(' ');
        return space == -1 ? "" : text.substring(space + 1).trim();
    }

    public String[] args() {
        String rest = argsText();
        return rest.isEmpty() ? new String[0] : rest.split("\\s+");
    }
}
