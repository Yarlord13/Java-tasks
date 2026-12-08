package bot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import bot.exception.ExternalApiException;
import bot.model.Game;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BggApiService {

    private static final Logger log = LoggerFactory.getLogger(BggApiService.class);
    private static final String BASE_URL = "https://boardgamegeek.com/xmlapi2";
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1500;
    private static final String USER_AGENT = "BoardGameHelperBot/1.0";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final String token;

    public BggApiService(@Value("${bgg.token:}") String token) {
        this.token = token == null ? "" : token.trim();
    }

    public List<Game> searchByName(String name) {
        String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8);
        String url = BASE_URL + "/search?query=" + encoded + "&type=boardgame";
        Document doc = fetch(url);
        NodeList items = doc.getElementsByTagName("item");
        List<Game> games = new ArrayList<>();
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            long id = Long.parseLong(item.getAttribute("id"));
            String primaryName = null;
            Integer year = null;

            NodeList names = item.getElementsByTagName("name");
            for (int j = 0; j < names.getLength(); j++) {
                Element n = (Element) names.item(j);
                if ("primary".equals(n.getAttribute("type"))) {
                    primaryName = n.getAttribute("value");
                    break;
                }
            }
            NodeList years = item.getElementsByTagName("yearpublished");
            if (years.getLength() > 0) {
                String value = ((Element) years.item(0)).getAttribute("value");
                if (!value.isBlank()) {
                    year = Integer.parseInt(value);
                }
            }
            if (primaryName != null) {
                games.add(Game.fromSearch(id, primaryName, year));
            }
        }
        return games;
    }

    public Optional<Game> findById(long id) {
        String url = BASE_URL + "/thing?id=" + id;
        Document doc = fetch(url);
        NodeList items = doc.getElementsByTagName("item");
        if (items.getLength() == 0) {
            return Optional.empty();
        }
        Element item = (Element) items.item(0);
        return Optional.of(parseFullGame(item));
    }

    private Game parseFullGame(Element item) {
        long id = Long.parseLong(item.getAttribute("id"));

        String name = null;
        NodeList names = item.getElementsByTagName("name");
        for (int i = 0; i < names.getLength(); i++) {
            Element n = (Element) names.item(i);
            if ("primary".equals(n.getAttribute("type"))) {
                name = n.getAttribute("value");
                break;
            }
        }

        Integer year = attrAsInt(item, "yearpublished");
        Integer minPlayers = attrAsInt(item, "minplayers");
        Integer maxPlayers = attrAsInt(item, "maxplayers");
        Integer playingTime = attrAsInt(item, "playingtime");

        String description = null;
        NodeList descriptions = item.getElementsByTagName("description");
        if (descriptions.getLength() > 0) {
            description = stripHtml(descriptions.item(0).getTextContent());
        }

        List<String> categories = new ArrayList<>();
        NodeList links = item.getElementsByTagName("link");
        for (int i = 0; i < links.getLength(); i++) {
            Element link = (Element) links.item(i);
            if ("boardgamecategory".equals(link.getAttribute("type"))) {
                categories.add(link.getAttribute("value"));
            }
        }

        return new Game(id, name, year, minPlayers, maxPlayers, playingTime, description, categories);
    }

    private Integer attrAsInt(Element item, String tag) {
        NodeList list = item.getElementsByTagName(tag);
        if (list.getLength() == 0) {
            return null;
        }
        String value = ((Element) list.item(0)).getAttribute("value");
        return value == null || value.isBlank() ? null : Integer.parseInt(value);
    }

    private Document fetch(String url) {
        if (token.isBlank()) {
            throw new ExternalApiException(
                    "BGG API требует токен. Зарегистрируйте приложение на https://boardgamegeek.com/applications, "
                            + "создайте токен и задайте BGG_TOKEN в .env.");
        }
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                        .GET()
                        .timeout(Duration.ofSeconds(15))
                        .header("User-Agent", USER_AGENT)
                        .header("Authorization", "Bearer " + token)
                        .build();
                HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

                int status = response.statusCode();
                // BGG отдаёт 202, пока запрос стоит в очереди — нужно повторить
                if (status == 202) {
                    log.info("BGG is processing request (attempt {})", attempt);
                    Thread.sleep(RETRY_DELAY_MS);
                    continue;
                }
                if (status == 401) {
                    throw new ExternalApiException(
                            "BGG не принял токен (401). Проверьте BGG_TOKEN: токен создаётся "
                                    + "в приложении на https://boardgamegeek.com/applications.");
                }
                if (status != 200) {
                    throw new ExternalApiException("BGG вернул код " + status);
                }
                if (response.body().isBlank()) {
                    log.info("BGG returned an empty body (attempt {})", attempt);
                    Thread.sleep(RETRY_DELAY_MS);
                    continue;
                }

                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setExpandEntityReferences(false);
                return factory.newDocumentBuilder()
                        .parse(new ByteArrayInputStream(response.body().getBytes(StandardCharsets.UTF_8)));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ExternalApiException("Запрос к BGG прерван", e);
            } catch (ExternalApiException e) {
                throw e;
            } catch (Exception e) {
                log.warn("BGG request failed (attempt {})", attempt, e);
            }
        }
        throw new ExternalApiException("BGG не ответил после " + MAX_RETRIES + " попыток. Попробуйте позже.");
    }

    private static String stripHtml(String raw) {
        if (raw == null) {
            return null;
        }
        return raw.replaceAll("<[^>]*>", "")
                .replaceAll("&[a-zA-Z]+;", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
