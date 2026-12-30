package de.eknoes.inofficialgolem;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Definiert die unterstützten News-Quellen mit Feed-URL, Anzeigename und Web-Hosts. */
public enum NewsSource {
    GOLEM("golem", "Golem.de", "https://rss.golem.de/rss.php?feed=RSS2.0",
            "golem.de", "www.golem.de", "forum.golem.de", "account.golem.de"),
    HEISE("heise", "heise online", "https://www.heise.de/newsticker/heise-atom.xml",
            "heise.de", "www.heise.de"),
    NOTEBOOKCHECK("notebookcheck", "Notebookcheck", "https://www.notebookcheck.com/News.37.100.html",
            "notebookcheck.com", "www.notebookcheck.com"),
    PLANETFOSS("planetfoss", "PlanetFOSS", "https://planetfoss.net/de/feed.xml",
            "planetfoss.net", "www.planetfoss.net"),
    FUTUREZONE("futurezone", "futurezone", "https://futurezone.at/xml/rss",
            "futurezone.at", "www.futurezone.at"),
    COMPUTERBASE("computerbase", "ComputerBase", "https://www.computerbase.de/rss/news.xml",
            "computerbase.de", "www.computerbase.de"),
    T3N("t3n", "t3n", "https://t3n.de/rss.xml",
            "t3n.de", "www.t3n.de", "pro.t3n.de"),
    WINFUTURE("winfuture", "WinFuture", "https://static.winfuture.de/feeds/WinFuture-News-rss2.0.xml",
            "winfuture.de", "www.winfuture.de", "static.winfuture.de"),
    NETZWELT("netzwelt", "netzwelt", "https://feeds.feedburner.com/netzwelt",
            "netzwelt.de", "www.netzwelt.de"),
    BASICTHINKING("basicthinking", "BASIC thinking", "https://www.basicthinking.de/blog/feed/",
            "basicthinking.de", "www.basicthinking.de");

    private final String id;
    private final String title;
    private final String feedUrl;
    private final Set<String> webHosts;

    NewsSource(String id, String title, String feedUrl, String... webHosts) {
        this.id = id;
        this.title = title;
        this.feedUrl = feedUrl;
        this.webHosts = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(webHosts)));
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getFeedUrl() {
        return feedUrl;
    }

    public boolean handlesHost(String host) {
        return host != null && webHosts.contains(host.toLowerCase(Locale.ROOT));
    }

    public static boolean isNewsHost(String host) {
        if (host == null) {
            return false;
        }
        for (NewsSource source : values()) {
            if (source.handlesHost(host)) {
                return true;
            }
        }
        return false;
    }

    /** Die vier bereits vor Version 1.4 vorhandenen Quellen sind standardmäßig sichtbar. */
    public static Set<NewsSource> defaultSources() {
        return EnumSet.of(GOLEM, HEISE, NOTEBOOKCHECK, PLANETFOSS);
    }

    public static NewsSource fromId(String id) {
        for (NewsSource source : values()) {
            if (source.id.equals(id)) {
                return source;
            }
        }
        return GOLEM;
    }
}
