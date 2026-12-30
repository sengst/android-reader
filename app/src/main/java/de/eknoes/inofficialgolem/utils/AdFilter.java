package de.eknoes.inofficialgolem.utils;

import de.eknoes.inofficialgolem.NewsSource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Erkennt Werbe- und Bezahlartikel anhand quellenbezogener Titel-, Kategorie- und URL-Marker. */
public final class AdFilter {

    public static final String[] AD_KEYWORDS = {"anzeige", "werbung", "sponsored", "pr", "advertisement"};

    private static final Pattern AD_PATTERN = Pattern.compile(
            "\\b(" + joinKeywords(AD_KEYWORDS) + ")\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern AD_TITLE_PATTERN = Pattern.compile(
            "^\\s*(?:\\[\\s*)?(anzeige|werbung|sponsored|pr|advertisement|advertorial)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern DEAL_TITLE_PATTERN = Pattern.compile(
            "\\b(angebote?|deals?|schnäppchen|rabatt|sale|shopping|blitzangebote)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static final String[] NOTEBOOKCHECK_AD_KEYWORDS = {
            "anzeige", "werbung", "sponsored", "pr", "advertisement", "ad", "adverticle",
            "advertorial", "advertising", "advertize"
    };
    private static final Pattern NOTEBOOKCHECK_AD_PATTERN = Pattern.compile(
            "\\b(" + joinKeywords(NOTEBOOKCHECK_AD_KEYWORDS) + ")\\b", Pattern.CASE_INSENSITIVE);

    /** Eindeutige Werbe-Kategorien; "Werbung" ist bewusst nicht enthalten, da dies auch ein Thema sein kann. */
    private static final Set<String> EXPLICIT_AD_CATEGORIES = new HashSet<>(Arrays.asList(
            "anzeige", "advertorial", "sponsored", "advertisement"));

    private static final Set<String> WINFUTURE_AD_CATEGORIES = new HashSet<>(Arrays.asList(
            "advertorial", "deals", "rabattaktion", "schnäppchen", "sale", "angebote",
            "sonderangebote", "shopping", "rabatt", "aktion", "blitzangebote", "preisvergleich",
            "Tarifangebot".toLowerCase(Locale.ROOT)));

    private AdFilter() {
    }

    public static boolean isAd(NewsSource source, String title, String subheading, String teaser) {
        return isAd(source, title, subheading, teaser, false, false, false, null);
    }

    public static boolean isAd(NewsSource source, String title, String subheading, String teaser,
                               boolean showHeisePlus) {
        return isAd(source, title, subheading, teaser, showHeisePlus, false, false, null);
    }

    public static boolean isAd(NewsSource source, String title, String subheading, String teaser,
                               boolean showHeisePlus, boolean showT3nPlus) {
        return isAd(source, title, subheading, teaser, showHeisePlus, showT3nPlus, false, null);
    }

    /**
     * Prüft einen Artikel. Bei neuen Quellen enthält subheading die Feed-Kategorien.
     * articleUrl wird für eindeutige gewerbliche Pfade wie netzwelt.de/schnaeppchen verwendet.
     */
    public static boolean isAd(NewsSource source, String title, String subheading, String teaser,
                               boolean showHeisePlus, boolean showT3nPlus, String articleUrl) {
        return isAd(source, title, subheading, teaser, showHeisePlus, showT3nPlus, false, articleUrl);
    }

    /** Prüft zusätzlich den separat schaltbaren Golem-(G+)-Filter. */
    public static boolean isAd(NewsSource source, String title, String subheading, String teaser,
                               boolean showHeisePlus, boolean showT3nPlus, boolean showGolemPlus,
                               String articleUrl) {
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
            case T3N:
                return (!showT3nPlus && isT3nPlusCategory(subheading))
                        || hasExplicitAdCategory(subheading) || hasAdTitleMarker(title);
            case WINFUTURE:
                return hasWinfutureAdCategory(subheading) || hasAdTitleMarker(title);
            case NETZWELT:
                return isNetzweltAd(title, articleUrl) || hasExplicitAdCategory(subheading);
            case FUTUREZONE:
            case COMPUTERBASE:
            case BASICTHINKING:
                return hasExplicitAdCategory(subheading) || hasAdTitleMarker(title);
            case GOLEM:
                return (!showGolemPlus && isGolemPlus(title))
                        || containsAdKeyword(title) || containsAdKeyword(subheading);
            default:
                return containsAdKeyword(title) || containsAdKeyword(subheading);
        }
    }

    /** Blendet Golem-Karrierewelt-Werbeblöcke unabhängig vom allgemeinen Werbefilter aus. */
    public static boolean isGolemKarrierewelt(NewsSource source, String title, String subheading,
                                              String teaser, String articleUrl) {
        if (source != NewsSource.GOLEM) {
            return false;
        }
        return containsKarrierewelt(title) || containsKarrierewelt(subheading)
                || containsKarrierewelt(teaser) || containsKarrierewelt(articleUrl);
    }

    private static boolean containsKarrierewelt(String field) {
        if (field == null) {
            return false;
        }
        String value = field.toLowerCase(Locale.ROOT);
        return value.contains("neues aus der golem karrierewelt")
                || value.contains("karrierewelt.golem.de")
                || value.contains("/specials/golemakademie");
    }

    /** Vermeidet die erst ab Android API 26 verfügbare Join-Methode. */
    private static String joinKeywords(String[] keywords) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < keywords.length; i++) {
            if (i > 0) {
                result.append('|');
            }
            result.append(keywords[i]);
        }
        return result.toString();
    }

    private static boolean containsAdKeyword(String field) {
        return field != null && AD_PATTERN.matcher(field).find();
    }

    private static boolean containsNotebookcheckAdKeyword(String field) {
        return field != null && NOTEBOOKCHECK_AD_PATTERN.matcher(field).find();
    }

    private static boolean hasAdTitleMarker(String title) {
        return title != null && AD_TITLE_PATTERN.matcher(title).find();
    }

    private static boolean hasExplicitAdCategory(String categories) {
        return hasCategory(categories, EXPLICIT_AD_CATEGORIES);
    }

    private static boolean hasWinfutureAdCategory(String categories) {
        return hasCategory(categories, WINFUTURE_AD_CATEGORIES);
    }

    private static boolean hasCategory(String categories, Set<String> expected) {
        if (categories == null) {
            return false;
        }
        for (String category : categories.split("[,;\\n]")) {
            if (expected.contains(category.trim().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isT3nPlusCategory(String categories) {
        if (categories == null) {
            return false;
        }
        for (String category : categories.split("[,;\\n]")) {
            String value = category.trim().toLowerCase(Locale.ROOT);
            if (value.startsWith("t3npro") || value.startsWith("t3nplus")
                    || value.equals("plus") || value.equals("t3n-plus") || value.equals("t3n plus")
                    || value.equals("t3n-pro") || value.equals("t3n pro")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isNetzweltAd(String title, String articleUrl) {
        if (hasAdTitleMarker(title)) {
            return true;
        }
        if (articleUrl == null) {
            return false;
        }
        String url = articleUrl.toLowerCase(Locale.ROOT);
        if (url.contains("/schnaeppchen/")) {
            return true;
        }
        return url.contains("/special/") && title != null && DEAL_TITLE_PATTERN.matcher(title).find();
    }

    private static boolean isGolemPlus(String title) {
        if (title == null) {
            return false;
        }
        String value = title.trim().toLowerCase(Locale.ROOT);
        return value.startsWith("(g+)") || value.startsWith("[g+]") || value.startsWith("g+");
    }

    private static boolean isHeisePlus(String title) {
        if (title == null) {
            return false;
        }
        String value = title.trim().toLowerCase(Locale.ROOT);
        return value.startsWith("heise+") || value.startsWith("++") || value.startsWith("+ ");
    }

    private static boolean isHeiseAngebot(String title) {
        return title != null && title.trim().toLowerCase(Locale.ROOT).startsWith("heise-angebot");
    }
}
