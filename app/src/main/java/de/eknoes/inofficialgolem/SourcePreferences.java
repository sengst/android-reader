package de.eknoes.inofficialgolem;

import android.content.Context;

import androidx.preference.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Zentriert Quellenauswahl, Reihenfolge, Darstellung und Refresh-Zeitpunkte. */
public final class SourcePreferences {
    public static final String ENABLED_SOURCES = "enabled_sources";
    public static final String SOURCE_ORDER = "source_order";
    public static final String ACCENT_COLORS = "feed_accent_colors";
    public static final String SOURCE_LOGOS = "feed_source_logos";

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
