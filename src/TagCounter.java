import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TagCounter implements Serializable {

    // Проста регулярка для HTML-тегів виду <tag ...>
    private static final Pattern TAG_PATTERN =
            Pattern.compile("<\\s*([a-zA-Z][a-zA-Z0-9]*)\\b[^>]*?>");

    /**
     * Завдання 4: підрахунок частоти тегів на сторінці.
     */
    public TagStats analyze(String urlString) throws IOException {
        URL url = new URL(urlString);

        Map<String, Integer> tagFreq = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                Matcher m = TAG_PATTERN.matcher(line);
                while (m.find()) {
                    String tagName = m.group(1).toLowerCase(Locale.ROOT);
                    tagFreq.merge(tagName, 1, Integer::sum);
                }
            }
        }

        return new TagStats(urlString, tagFreq);
    }

    /**
     * a) Вивід в лексикографічному порядку за тегами.
     */
    public void printByTagName(TagStats stats) {
        System.out.println("Теги у лексикографічному порядку:");
        stats.getTagFrequency().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> System.out.println(e.getKey() + " = " + e.getValue()));
    }

    /**
     * b) Вивід в порядку зростання частоти.
     */
    public void printByFrequency(TagStats stats) {
        System.out.println("Теги у порядку зростання частоти:");
        stats.getTagFrequency().entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Integer>, Integer>comparing(Map.Entry::getValue)
                        .thenComparing(Map.Entry::getKey))
                .forEach(e -> System.out.println(e.getKey() + " = " + e.getValue()));
    }
}
