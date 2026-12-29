package de.eknoes.inofficialgolem.updater;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Dekodiert Feed-Bytes anhand von BOM, HTTP- und XML-Charset. */
public final class FeedDecoder {
    private static final Pattern HTTP_CHARSET = Pattern.compile(
            "charset\\s*=\\s*[\"']?([^;\"'\\s]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern XML_ENCODING = Pattern.compile(
            "<\\?xml[^>]*encoding\\s*=\\s*[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE);

    private FeedDecoder() {
    }

    public static String decode(byte[] data, String contentType) {
        if (data == null || data.length == 0) {
            return "";
        }

        Bom bom = detectBom(data);
        if (bom != null) {
            return new String(data, bom.offset, data.length - bom.offset, bom.charset);
        }

        Charset httpCharset = findHttpCharset(contentType);
        if (httpCharset != null) {
            return new String(data, httpCharset);
        }

        Charset xmlCharset = detectXmlCharset(data);
        if (xmlCharset != null) {
            return new String(data, xmlCharset);
        }

        return new String(data, StandardCharsets.UTF_8);
    }

    private static Charset findHttpCharset(String contentType) {
        if (contentType == null) {
            return null;
        }
        Matcher matcher = HTTP_CHARSET.matcher(contentType);
        return matcher.find() ? charsetOrNull(matcher.group(1)) : null;
    }

    private static Charset detectXmlCharset(byte[] data) {
        if (data.length >= 4) {
            if (data[0] == 0 && data[1] == '<' && data[2] == 0 && data[3] == '?') {
                return StandardCharsets.UTF_16BE;
            }
            if (data[0] == '<' && data[1] == 0 && data[2] == '?' && data[3] == 0) {
                return StandardCharsets.UTF_16LE;
            }
        }

        int prefixLength = Math.min(data.length, 512);
        String prefix = new String(data, 0, prefixLength, StandardCharsets.ISO_8859_1);
        Matcher matcher = XML_ENCODING.matcher(prefix);
        return matcher.find() ? charsetOrNull(matcher.group(1)) : null;
    }

    private static Charset charsetOrNull(String name) {
        try {
            return Charset.forName(name.trim());
        } catch (Exception ignored) {
            return null;
        }
    }

    private static Bom detectBom(byte[] data) {
        if (startsWith(data, 0xEF, 0xBB, 0xBF)) {
            return new Bom(StandardCharsets.UTF_8, 3);
        }
        if (startsWith(data, 0xFF, 0xFE)) {
            return new Bom(StandardCharsets.UTF_16LE, 2);
        }
        if (startsWith(data, 0xFE, 0xFF)) {
            return new Bom(StandardCharsets.UTF_16BE, 2);
        }
        return null;
    }

    private static boolean startsWith(byte[] data, int... prefix) {
        if (data.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if ((data[i] & 0xFF) != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static final class Bom {
        final Charset charset;
        final int offset;

        Bom(Charset charset, int offset) {
            this.charset = charset;
            this.offset = offset;
        }
    }
}
