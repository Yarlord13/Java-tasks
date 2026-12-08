package bot.keyboard;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class KeyboardFactory {

    public ReplyKeyboardMarkup mainMenu() {
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow first = new KeyboardRow();
        first.add("/random");
        first.add("/collection");
        rows.add(first);

        KeyboardRow second = new KeyboardRow();
        second.add("/help");
        second.add("/recommend 4 60");
        rows.add(second);

        markup.setKeyboard(rows);
        markup.setResizeKeyboard(true);
        return markup;
    }
}
