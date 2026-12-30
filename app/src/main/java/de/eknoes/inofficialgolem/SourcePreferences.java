package de.eknoes.inofficialgolem;

import android.content.Context;

import androidx.preference.PreferenceManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Zentriert die Auswahl sichtbarer Quellen und die quellenbezogenen Refresh-Zeitpunkte. */
public final class SourcePreferences {
    public static final String ENABLED_SOURCES = "enabled_sources";

    private SourcePreferences() {
    }

    public static List<NewsSource> getEnabledSources(Context context) {
        Set<String> selected = PreferenceManager.getDefaultSharedPreferences(context)
                .getStringSet(ENABLED_SOURCES, null);
        return selectSources(selected);
    }

    /** Sortiert die ungeordnete Preference-Auswahl stabil nach der Enum-Reihenfolge. */
    static List<NewsSource> selectSources(Set<String> selectedIds) {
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
        return result;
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
