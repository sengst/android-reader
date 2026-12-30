package de.eknoes.inofficialgolem.utils;

import java.util.Locale;

/** Farbwerte und Kontrastberechnung für individuell eingestellte Quellenhintergründe. */
public final class SourceColorUtils {
    public static final int LIGHT_TEXT = 0xFFFFFFFF;
    public static final int DARK_TEXT = 0xFF000000;

    private SourceColorUtils() {
    }

    /** Akzeptiert sechs Hex-Ziffern mit oder ohne führendes # und erzwingt volle Deckkraft. */
    public static Integer parseHexColor(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        }
        if (!normalized.matches("[0-9a-fA-F]{6}")) {
            return null;
        }
        try {
            return 0xFF000000 | Integer.parseInt(normalized, 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String formatHexColor(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    public static double contrastRatio(int first, int second) {
        double firstLuminance = relativeLuminance(first);
        double secondLuminance = relativeLuminance(second);
        double lighter = Math.max(firstLuminance, secondLuminance);
        double darker = Math.min(firstLuminance, secondLuminance);
        return (lighter + 0.05) / (darker + 0.05);
    }

    /** Wählt automatisch die besser lesbare helle oder dunkle Textfarbe. */
    public static int readableTextColor(int background) {
        return contrastRatio(background, LIGHT_TEXT) >= contrastRatio(background, DARK_TEXT)
                ? LIGHT_TEXT : DARK_TEXT;
    }

    private static double relativeLuminance(int color) {
        double red = linearize((color >> 16) & 0xFF);
        double green = linearize((color >> 8) & 0xFF);
        double blue = linearize(color & 0xFF);
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
    }

    private static double linearize(int channel) {
        double value = channel / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }
}
