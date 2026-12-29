package de.eknoes.inofficialgolem.utils;

import java.util.regex.Pattern;

/**
 * Detects advertisement entries in the Golem feed.
 * Ads are identified by keywords like "Anzeige", "Werbung", "Sponsored" or "PR"
 * in the header (subheading) or title of an article.
 * Keywords are matched as whole words (case-insensitive) to avoid false
 * positives, e.g. "PR" does not match "Projekt" or "April".
 */
public final class AdFilter {

    /** Keywords that mark an article as advertisement (matched as whole words). */
    public static final String[] AD_KEYWORDS = {"anzeige", "werbung", "sponsored", "pr"};

    private static final Pattern AD_PATTERN = Pattern.compile(
            "\\b(" + String.join("|", AD_KEYWORDS) + ")\\b",
            Pattern.CASE_INSENSITIVE);

    private AdFilter() {
    }

    /**
     * Returns true if any of the given fields contains an ad keyword as a whole word
     * (case-insensitive). Null fields are ignored.
     */
    public static boolean isAd(String... fields) {
        if (fields == null) {
            return false;
        }
        for (String field : fields) {
            if (field != null && AD_PATTERN.matcher(field).find()) {
                return true;
            }
        }
        return false;
    }
}
