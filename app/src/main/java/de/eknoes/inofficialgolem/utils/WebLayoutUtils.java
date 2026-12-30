package de.eknoes.inofficialgolem.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Zentrale User-Agent- und Viewport-Werte für die globale Artikelansicht. */
public final class WebLayoutUtils {
    public static final String PREFERENCE_KEY = "article_layout";
    public static final String SYSTEM = "system";
    public static final String MOBILE = "mobile";
    public static final String DESKTOP = "desktop";

    private static final Pattern CHROME_VERSION = Pattern.compile("Chrome/([0-9.]+)");
    private static final String FALLBACK_CHROME_VERSION = "131.0.0.0";

    private WebLayoutUtils() {
    }

    public static String normalize(String layout) {
        return MOBILE.equals(layout) || DESKTOP.equals(layout) ? layout : SYSTEM;
    }

    public static String userAgentFor(String layout, String defaultUserAgent) {
        String normalized = normalize(layout);
        if (DESKTOP.equals(normalized)) {
            String version = FALLBACK_CHROME_VERSION;
            if (defaultUserAgent != null) {
                Matcher matcher = CHROME_VERSION.matcher(defaultUserAgent);
                if (matcher.find()) {
                    version = matcher.group(1);
                }
            }
            return "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                    + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + version
                    + " Safari/537.36";
        }
        if (MOBILE.equals(normalized)) {
            if (defaultUserAgent == null || defaultUserAgent.trim().isEmpty()) {
                return "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/" + FALLBACK_CHROME_VERSION
                        + " Mobile Safari/537.36";
            }
            if (defaultUserAgent.contains("Mobile")) {
                return defaultUserAgent;
            }
            return defaultUserAgent.replace(" Safari/", " Mobile Safari/");
        }
        return defaultUserAgent;
    }

    public static boolean useWideViewPortFor(String layout) {
        return DESKTOP.equals(normalize(layout));
    }

    public static boolean loadWithOverviewModeFor(String layout) {
        return DESKTOP.equals(normalize(layout));
    }
}
