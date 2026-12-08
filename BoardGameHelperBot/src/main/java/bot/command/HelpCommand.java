package bot.command;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Component
public class HelpCommand implements BotCommand {

    private final List<BotCommand> all;

    public HelpCommand(@Lazy List<BotCommand> all) {
        this.all = all;
    }

    @Override
    public String name() { return "/help"; }

    @Override
    public String description() { return "Список команд"; }

    @Override
    public String execute(CommandContext ctx) {
        StringBuilder sb = new StringBuilder("*Доступные команды:*\n\n");
        // Spring исключает собственный бин из коллекции при self-инъекции,
        // поэтому HelpCommand добавляет себя в список вручную.
        Stream.concat(all.stream(), Stream.of(this))
                .distinct()
                .sorted(Comparator.comparing(BotCommand::name))
                .forEach(c -> sb.append(c.name())
                        .append(" — ")
                        .append(c.description())
                        .append("\n"));
        return sb.toString();
    }
}
