package de.eknoes.inofficialgolem.utils;

import de.eknoes.inofficialgolem.NewsSource;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Erkennt Werbe- und Bezahlartikel in den News-Feeds.
 * Die Regeln sind quellenabhaengig:
 * - Golem: Keywords als ganze Woerter in Header (Subheading) und Titel
 * - heise: zusaetzlich Plus-Artikel ("heise+ | ...") und Eigenwerbung ("heise-Angebot: ...")
 * - Notebookcheck: Keywords auch im Teaser, zusaetzlich "Ad", "Adverticle", "Advertorial", "Advertising", "Advertize" und "Sponsored"
 * - PlanetFOSS: kein Werbefilter
 * Keywords werden als ganze Woerter gematcht (case-insensitiv), damit z.B. "PR"
 * nicht "Projekt" oder "April" trifft.
 */
public final class AdFilter {

    /** Keywords, die einen Artikel als Werbung kennzeichnen (als ganze Worte). */
    public static final String[] AD_KEYWORDS = {"anzeige", "werbung", "sponsored", "pr", "advertisement"};

    private static final Pattern AD_PATTERN = Pattern.compile(
            "\\b(" + String.join("|", AD_KEYWORDS) + ")\\b",
            Pattern.CASE_INSENSITIVE);

    /** Zusaetzliche Notebookcheck-Kennzeichnungen, als ganze Worte und case-insensitiv. */
    private static final String[] NOTEBOOKCHECK_AD_KEYWORDS = {
            "anzeige", "werbung", "sponsored", "pr", "advertisement", "ad", "adverticle", "advertorial", "advertising", "advertize"
    };
    private static final Pattern NOTEBOOKCHECK_AD_PATTERN = Pattern.compile(
            "\\b(" + String.join("|", NOTEBOOKCHECK_AD_KEYWORDS) + ")\\b",
            Pattern.CASE_INSENSITIVE);

    private AdFilter() {
    }

    /**
     * Prueft einen Artikel anhand der Regeln seiner News-Quelle.
     * Null-Felder werden ignoriert.
     */
    public static boolean isAd(NewsSource source, String title, String subheading, String teaser) {
        return isAd(source, title, subheading, teaser, false);
    }

    /**
     * Prueft einen Artikel und beruecksichtigt die separate Einstellung fuer heise+-Artikel.
     */
    public static boolean isAd(NewsSource source, String title, String subheading, String teaser,
                               boolean showHeisePlus) {
        switch (source) {
            case HEISE:
                return (!showHeisePlus && (isHeisePlus(title) || isHeisePlus(subheading)))
                        || isHeiseAngebot(title) || isHeiseAngebot(subheading)
                        || containsAdKeyword(title) || containsAdKeyword(subheading);
            case NOTEBOOKCHECK:
                return containsNotebookcheckAdKeyword(title) || containsNotebookcheckAdKeyword(subheading)
                        || containsNotebookcheckAdKeyword(teaser);
            case PLANETFOSS:
                return false;
            case GOLEM:
            default:
                return containsAdKeyword(title) || containsAdKeyword(subheading);
        }
    }

    private static boolean containsAdKeyword(String field) {
        return field != null && AD_PATTERN.matcher(field).find();
    }

    private static boolean containsNotebookcheckAdKeyword(String field) {
        return field != null && NOTEBOOKCHECK_AD_PATTERN.matcher(field).find();
    }

    /** heise+-Bezahlartikel erkennen, z.B. "heise+ | Titel". */
    private static boolean isHeisePlus(String title) {
        if (title == null) {
            return false;
        }
        String t = title.trim().toLowerCase(Locale.ROOT);
        return t.startsWith("heise+") || t.startsWith("++") || t.startsWith("+ ");
    }

    /** Eigenwerbung von heise erkennen, z.B. "heise-Angebot: iX-Workshop ...". */
    private static boolean isHeiseAngebot(String title) {
        return title != null && title.trim().toLowerCase(Locale.ROOT).startsWith("heise-angebot");
    }
}
