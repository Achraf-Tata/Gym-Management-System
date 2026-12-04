package gym3.service;

import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

final class SearchText {
    private SearchText() {
    }

    static boolean contains(String query, String... values) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String key = query.toLowerCase(Locale.ROOT);
        return Stream.of(values)
                .filter(Objects::nonNull)
                .anyMatch(value -> value.toLowerCase(Locale.ROOT).contains(key));
    }
}
