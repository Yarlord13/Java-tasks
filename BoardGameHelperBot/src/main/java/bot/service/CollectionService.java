package bot.service;

import org.springframework.stereotype.Service;
import bot.exception.BotException;
import bot.model.Game;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class CollectionService {

    private final Map<Long, List<Game>> collections = new ConcurrentHashMap<>();

    public void add(Long userId, Game game) {
        List<Game> list = collections.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>());
        boolean exists = list.stream().anyMatch(g -> g.id() == game.id());
        if (exists) {
            throw new BotException("Игра «" + game.name() + "» уже есть в вашей коллекции.");
        }
        list.add(game);
    }

    public void removeByName(Long userId, String name) {
        List<Game> list = collections.get(userId);
        if (list == null || list.isEmpty()) {
            throw new BotException("Коллекция пуста.");
        }
        boolean removed = list.removeIf(g -> g.name().equalsIgnoreCase(name));
        if (!removed) {
            throw new BotException("Игры с названием «" + name + "» нет в коллекции.");
        }
    }

    public List<Game> get(Long userId) {
        return List.copyOf(collections.getOrDefault(userId, List.of()));
    }
}
