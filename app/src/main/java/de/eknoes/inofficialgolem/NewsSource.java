package de.eknoes.inofficialgolem;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Definiert News-Quellen mit Feed, Impressum, Anzeigename und Web-Hosts. */
public enum NewsSource {
    GOLEM("golem", "Golem.de", "https://rss.golem.de/rss.php?feed=RSS2.0",
            "https://www.golem.de/sonstiges/impressum.html",
            "golem.de", "www.golem.de", "forum.golem.de", "account.golem.de"),
    HEISE("heise", "heise online", "https://www.heise.de/newsticker/heise-atom.xml",
            "https://www.heise.de/impressum.html", "heise.de", "www.heise.de"),
    NOTEBOOKCHECK("notebookcheck", "Notebookcheck", "https://www.notebookcheck.com/News.37.100.html",
            "https://www.notebookcheck.com/Impressum.45.0.html",
            "notebookcheck.com", "www.notebookcheck.com"),
    PLANETFOSS("planetfoss", "PlanetFOSS", "https://planetfoss.net/de/feed.xml",
            "https://planetfoss.net/impressum/", "planetfoss.net", "www.planetfoss.net"),
    FUTUREZONE("futurezone", "futurezone", "https://futurezone.at/xml/rss",
            "https://futurezone.at/info/impressum-offenlegung/24808955",
            "futurezone.at", "www.futurezone.at"),
    COMPUTERBASE("computerbase", "ComputerBase", "https://www.computerbase.de/rss/news.xml",
            "https://www.computerbase.de/impressum/", "computerbase.de", "www.computerbase.de"),
    T3N("t3n", "t3n", "https://t3n.de/rss.xml", "https://t3n.de/impressum/",
            "t3n.de", "www.t3n.de", "pro.t3n.de", "shop.t3n.de"),
    WINFUTURE("winfuture", "WinFuture", "https://static.winfuture.de/feeds/WinFuture-News-rss2.0.xml",
            "https://winfuture.de/impressum.html",
            "winfuture.de", "www.winfuture.de", "static.winfuture.de"),
    NETZWELT("netzwelt", "netzwelt", "https://feeds.feedburner.com/netzwelt",
            "https://www.netzwelt.de/impressum.html", "netzwelt.de", "www.netzwelt.de"),
    BASICTHINKING("basicthinking", "BASIC thinking", "https://www.basicthinking.de/blog/feed/",
            "https://www.basicthinking.de/blog/imprint/",
            "basicthinking.de", "www.basicthinking.de");

    private final String id;
    private final String title;
    private final String feedUrl;
    private final String imprintUrl;
    private final Set<String> webHosts;

    NewsSource(String id, String title, String feedUrl, String imprintUrl, String... webHosts) {
        this.id = id;
        this.title = title;
        this.feedUrl = feedUrl;
        this.imprintUrl = imprintUrl;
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

    public String getImprintUrl() {
        return imprintUrl;
    }

    public int getAccentColorResId() {
        switch (this) {
            case GOLEM:
                return R.color.source_golem_accent;
            case HEISE:
                return R.color.source_heise_accent;
            case NOTEBOOKCHECK:
                return R.color.source_notebookcheck_accent;
            case PLANETFOSS:
                return R.color.source_planetfoss_accent;
            case FUTUREZONE:
                return R.color.source_futurezone_accent;
            case COMPUTERBASE:
                return R.color.source_computerbase_accent;
            case T3N:
                return R.color.source_t3n_accent;
            case WINFUTURE:
                return R.color.source_winfuture_accent;
            case NETZWELT:
                return R.color.source_netzwelt_accent;
            case BASICTHINKING:
                return R.color.source_basicthinking_accent;
            default:
                return 0;
        }
    }

    public int getLogoResId() {
        switch (this) {
            case GOLEM:
                return R.drawable.source_golem_logo;
            case HEISE:
                return R.drawable.source_heise_logo;
            case NOTEBOOKCHECK:
                return R.drawable.source_notebookcheck_logo;
            case PLANETFOSS:
                return R.drawable.source_planetfoss_logo;
            case FUTUREZONE:
                return R.drawable.source_futurezone_logo;
            case COMPUTERBASE:
                return R.drawable.source_computerbase_logo;
            case T3N:
                return R.drawable.source_t3n_logo;
            case WINFUTURE:
                return R.drawable.source_winfuture_logo;
            case NETZWELT:
                return R.drawable.source_netzwelt_logo;
            case BASICTHINKING:
                return R.drawable.source_basicthinking_logo;
            default:
                return 0;
        }
    }

    public String getHomepageUrl() {
        switch (this) {
            case GOLEM:
                return "https://www.golem.de/";
            case HEISE:
                return "https://www.heise.de/";
            case NOTEBOOKCHECK:
                return "https://www.notebookcheck.com/";
            case PLANETFOSS:
                return "https://planetfoss.net/";
            case FUTUREZONE:
                return "https://futurezone.at/";
            case COMPUTERBASE:
                return "https://www.computerbase.de/";
            case T3N:
                return "https://t3n.de/";
            case WINFUTURE:
                return "https://winfuture.de/";
            case NETZWELT:
                return "https://www.netzwelt.de/";
            case BASICTHINKING:
                return "https://www.basicthinking.de/blog/";
            default:
                return "https://www.golem.de/";
        }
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
