package de.eknoes.inofficialgolem;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import de.eknoes.inofficialgolem.utils.SourceColorUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Zentriert Quellenauswahl, Reihenfolge, Darstellung und Refresh-Zeitpunkte. */
public final class SourcePreferences {
    public static final String ENABLED_SOURCES = "enabled_sources";
    public static final String SOURCE_ORDER = "source_order";
    public static final String ACCENT_COLORS = "feed_accent_colors";
    public static final String SOURCE_LOGOS = "feed_source_logos";
    public static final String SOURCE_COLOR_PREFIX = "feed_color_";
    public static final String CARD_STYLE = "card_style";
    public static final String CARD_ELEVATED = "elevated";
    public static final String CARD_FILLED = "filled";
    public static final String CARD_OUTLINED = "outlined";
    public static final String CARD_BACKGROUND_COLOR = "card_background_color";
    public static final String CARD_TEXT_COLOR = "card_text_color";
    public static final String SOURCE_BAR_STYLE = "source_bar_style";
    public static final String SOURCE_BAR_LEGACY = "legacy";
    public static final String SOURCE_BAR_M3 = "m3";

    private SourcePreferences() {
    }

    public static List<NewsSource> getEnabledSources(Context context) {
        android.content.SharedPreferences preferences =
                PreferenceManager.getDefaultSharedPreferences(context);
        Set<String> selected = preferences.getStringSet(ENABLED_SOURCES, null);
        String order = preferences.getString(SOURCE_ORDER, null);
        return selectSources(selected, order);
    }

    public static void saveSourceOrder(Context context, List<NewsSource> sources) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putString(SOURCE_ORDER, serializeSourceOrder(sources))
                .apply();
    }

    static String serializeSourceOrder(List<NewsSource> sources) {
        StringBuilder result = new StringBuilder();
        if (sources != null) {
            for (NewsSource source : sources) {
                if (result.length() > 0) {
                    result.append(',');
                }
                result.append(source.getId());
            }
        }
        return result.toString();
    }

    public static boolean isAccentEnabled(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(ACCENT_COLORS, false);
    }

    public static boolean showSourceLogos(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(SOURCE_LOGOS, false);
    }

    /** Sortiert die Auswahl stabil nach der Enum-Reihenfolge. */
    static List<NewsSource> selectSources(Set<String> selectedIds) {
        return selectSources(selectedIds, null);
    }

    /** Wendet die gespeicherte Reihenfolge an und hängt neue Quellen hinten an. */
    static List<NewsSource> selectSources(Set<String> selectedIds, String orderedIds) {
        List<NewsSource> result = new ArrayList<>();
        if (selectedIds != null) {
            for (NewsSource source : NewsSource.values()) {
                if (selectedIds.contains(source.getId())) {
                    result.add(source);
                }
            }
        }
        if (result.isEmpty()) {
            result.addAll(NewsSource.defaultSources());
        }
        if (orderedIds == null || orderedIds.trim().isEmpty()) {
            return result;
        }

        List<NewsSource> ordered = new ArrayList<>();
        for (String id : orderedIds.split(",")) {
            NewsSource source = findById(id.trim());
            if (source != null && result.contains(source) && !ordered.contains(source)) {
                ordered.add(source);
            }
        }
        for (NewsSource source : result) {
            if (!ordered.contains(source)) {
                ordered.add(source);
            }
        }
        return ordered;
    }

    private static NewsSource findById(String id) {
        for (NewsSource source : NewsSource.values()) {
            if (source.getId().equals(id)) {
                return source;
            }
        }
        return null;
    }

    /** Gibt die individuelle Farbe oder die unveränderte Markenfarbe der Quelle zurück. */
    public static int getSourceColor(Context context, NewsSource source) {
        String stored = PreferenceManager.getDefaultSharedPreferences(context)
                .getString(SOURCE_COLOR_PREFIX + source.getId(), null);
        Integer customColor = SourceColorUtils.parseHexColor(stored);
        return customColor != null ? customColor : ContextCompat.getColor(context, source.getAccentColorResId());
    }

    public static void saveSourceColor(Context context, NewsSource source, int color) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putString(SOURCE_COLOR_PREFIX + source.getId(), SourceColorUtils.formatHexColor(color))
                .apply();
    }

    public static void resetSourceColor(Context context, NewsSource source) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .remove(SOURCE_COLOR_PREFIX + source.getId()).apply();
    }

    public static boolean hasCustomSourceColor(Context context, NewsSource source) {
        String stored = PreferenceManager.getDefaultSharedPreferences(context)
                .getString(SOURCE_COLOR_PREFIX + source.getId(), null);
        return SourceColorUtils.parseHexColor(stored) != null;
    }

    public static int getCardBackgroundColor(Context context) {
        return getStoredColor(context, CARD_BACKGROUND_COLOR, R.color.colorSurface);
    }

    public static boolean hasCustomCardBackgroundColor(Context context) {
        return hasStoredColor(context, CARD_BACKGROUND_COLOR);
    }

    public static void saveCardBackgroundColor(Context context, int color) {
        saveStoredColor(context, CARD_BACKGROUND_COLOR, color);
    }

    public static void resetCardBackgroundColor(Context context) {
        resetStoredColor(context, CARD_BACKGROUND_COLOR);
    }

    public static int getCardTextColor(Context context) {
        return getStoredColor(context, CARD_TEXT_COLOR, R.color.colorOnSurface);
    }

    public static boolean hasCustomCardTextColor(Context context) {
        return hasStoredColor(context, CARD_TEXT_COLOR);
    }

    public static void saveCardTextColor(Context context, int color) {
        saveStoredColor(context, CARD_TEXT_COLOR, color);
    }

    public static void resetCardTextColor(Context context) {
        resetStoredColor(context, CARD_TEXT_COLOR);
    }

    private static int getStoredColor(Context context, String key, int defaultColorResource) {
        int defaultColor = ContextCompat.getColor(context, defaultColorResource);
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getInt(key, defaultColor) | 0xFF000000;
    }

    private static boolean hasStoredColor(Context context, String key) {
        return PreferenceManager.getDefaultSharedPreferences(context).contains(key);
    }

    private static void saveStoredColor(Context context, String key, int color) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putInt(key, color | 0xFF000000).apply();
    }

    private static void resetStoredColor(Context context, String key) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().remove(key).apply();
    }

    public static String getCardStyle(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(CARD_STYLE, CARD_OUTLINED);
    }

    public static String getSourceBarStyle(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(context)
                .getString(SOURCE_BAR_STYLE, SOURCE_BAR_LEGACY);
    }

    public static String refreshKey(NewsSource source) {
        return "last_refresh_" + source.getId();
    }

    public static void resetRefreshTimes(Context context) {
        android.content.SharedPreferences.Editor editor = PreferenceManager
                .getDefaultSharedPreferences(context).edit().remove("last_refresh");
        for (NewsSource source : NewsSource.values()) {
            editor.remove(refreshKey(source));
        }
        editor.apply();
    }
}
