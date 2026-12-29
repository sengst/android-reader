package de.eknoes.inofficialgolem.updater;

import java.net.URI;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Hilfsfunktionen zum Lesen von Vorschaubildern aus Artikel-HTML. */
public final class FeedHtml {
    private static final Pattern META_TAG = Pattern.compile(
            "<meta\\b[^>]*>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern ATTRIBUTE = Pattern.compile(
            "([A-Za-z_:][-A-Za-z0-9_:.]*)\\s*=\\s*([\"'])(.*?)\\2",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private FeedHtml() {
    }

    public static String extractOgImage(String html, String articleUrl) {
        if (html == null) {
            return null;
        }

        String twitterImage = null;
        Matcher tags = META_TAG.matcher(html);
        while (tags.find()) {
            Map<String, String> attributes = readAttributes(tags.group());
            String key = attributes.get("property");
            if (key == null) {
                key = attributes.get("name");
            }
            if (key == null) {
                continue;
            }

            key = key.toLowerCase(Locale.ROOT);
            String content = attributes.get("content");
            if (key.equals("og:image") || key.equals("og:image:url")) {
                String image = normalizeImageUrl(content, articleUrl);
                if (image != null) {
                    return image;
                }
            } else if (key.equals("twitter:image") && twitterImage == null) {
                twitterImage = content;
            }
        }
        return normalizeImageUrl(twitterImage, articleUrl);
    }

    public static String normalizeImageUrl(String value, String articleUrl) {
        if (value == null) {
            return null;
        }

        String url = decodeEntities(value.trim());
        if (url.isEmpty()) {
            return null;
        }
        if (url.startsWith("//")) {
            url = "https:" + url;
        }

        try {
            URI base = articleUrl == null ? null : URI.create(articleUrl);
            URI resolved = base == null ? URI.create(url) : base.resolve(url);
            if (!resolved.isAbsolute()) {
                return null;
            }
            String scheme = resolved.getScheme();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                return null;
            }

            String result = resolved.toString();
            if (result.startsWith("http://")) {
                result = "https://" + result.substring("http://".length());
            }
            return result;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static Map<String, String> readAttributes(String tag) {
        Map<String, String> attributes = new HashMap<>();
        Matcher matcher = ATTRIBUTE.matcher(tag);
        while (matcher.find()) {
            attributes.put(matcher.group(1).toLowerCase(Locale.ROOT), matcher.group(3));
        }
        return attributes;
    }

    private static String decodeEntities(String value) {
        return value.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }
}
