package de.eknoes.inofficialgolem.utils;

import java.util.List;

/** Ermittelt die Wiederherstellungsposition einer Artikelliste. */
public final class ListPositionUtils {
    private ListPositionUtils() {
    }

    public static int resolveArticlePosition(List<String> articleUrls, String preferredUrl,
                                             int fallbackPosition) {
        if (articleUrls == null || articleUrls.isEmpty()) {
            return 0;
        }

        if (preferredUrl != null) {
            for (int i = 0; i < articleUrls.size(); i++) {
                if (preferredUrl.equals(articleUrls.get(i))) {
                    return i;
                }
            }
        }

        return Math.max(0, Math.min(fallbackPosition, articleUrls.size() - 1));
    }
}
