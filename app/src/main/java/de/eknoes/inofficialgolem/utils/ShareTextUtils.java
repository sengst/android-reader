package de.eknoes.inofficialgolem.utils;

/** Erstellt Teilen-Texte ohne "null"- oder doppelten Trennzeichen. */
public final class ShareTextUtils {
    private ShareTextUtils() {
    }

    public static String buildArticleShareText(String subheading, String title, String link) {
        StringBuilder result = new StringBuilder();
        if (hasText(subheading)) {
            result.append(subheading.trim()).append(": ");
        }
        if (hasText(title)) {
            result.append(title.trim());
        }
        if (result.length() > 0 && hasText(link)) {
            result.append(" - ");
        }
        if (hasText(link)) {
            result.append(link.trim());
        }
        return result.toString();
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
