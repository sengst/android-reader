package de.eknoes.inofficialgolem.utils;

import java.util.Locale;

/**
 * Detects advertisement entries in the Golem feed.
 * Ads are identified by keywords like "Anzeige" or "Werbung"
 * in the header (subheading), title or teaser text.
 */
public final class AdFilter {

    /** Keywords (lowercase) that mark an article as advertisement. */
    public static final String[] AD_KEYWORDS = {"anzeige", "werbung"};

    private AdFilter() {
    }

    /**
     * Returns true if any of the given fields contains an ad keyword
     * (case-insensitive). Null fields are ignored.
     */
    public static boolean isAd(String... fields) {
        if (fields == null) {
            return false;
        }
        for (String field : fields) {
            if (field == null) {
                continue;
            }
            String lower = field.toLowerCase(Locale.ROOT);
            for (String keyword : AD_KEYWORDS) {
                if (lower.contains(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }
}
