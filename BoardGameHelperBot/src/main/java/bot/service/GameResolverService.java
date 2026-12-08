package bot.service;

import org.springframework.stereotype.Service;
import bot.exception.AmbiguousGameException;
import bot.exception.ExternalApiException;
import bot.exception.GameNotFoundException;
import bot.model.Game;

import java.util.List;

@Service
public class GameResolverService {

    private final BggApiService bgg;

    public GameResolverService(BggApiService bgg) {
        this.bgg = bgg;
    }

    public Game resolveUnique(String query) {
        List<Game> found = bgg.searchByName(query);
        if (found.isEmpty()) {
            throw new GameNotFoundException("Игра «" + query + "» не найдена.");
        }

        List<Game> exact = found.stream()
                .filter(g -> g.name().equalsIgnoreCase(query))
                .toList();

        if (exact.size() == 1) {
            return loadFull(exact.get(0));
        }
        if (exact.size() > 1) {
            throw new AmbiguousGameException(exact);
        }
        if (found.size() == 1) {
            return loadFull(found.get(0));
        }
        throw new AmbiguousGameException(found);
    }

    private Game loadFull(Game game) {
        return bgg.findById(game.id()).orElseThrow(
                () -> new ExternalApiException("Не удалось загрузить данные игры «" + game.name() + "»")
        );
    }
}
