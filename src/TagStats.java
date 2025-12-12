import java.io.Serializable;
import java.util.Collections;
import java.util.Map;

public class TagStats implements Serializable {
    private final String url;
    private final Map<String, Integer> tagFrequency;

    public TagStats(String url, Map<String, Integer> tagFrequency) {
        this.url = url;
        this.tagFrequency = tagFrequency;
    }

    public String getUrl() {
        return url;
    }

    public Map<String, Integer> getTagFrequency() {
        return Collections.unmodifiableMap(tagFrequency);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("URL: " + url + System.lineSeparator());
        sb.append("Теги та частота:").append(System.lineSeparator());
        tagFrequency.forEach((tag, count) ->
                sb.append(tag).append(" = ").append(count).append(System.lineSeparator()));
        return sb.toString();
    }
}
