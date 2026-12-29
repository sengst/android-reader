successfully downloaded text file (SHA: 84fff826aca30e1aff52ecbdaf07097558b56c66)
package de.eknoes.inofficialgolem;

/**
 * Definiert die unterstuetzten News-Quellen mit Feed-URL und Anzeigename.
 */
public enum NewsSource {
    GOLEM("golem", "Golem.de", "https://rss.golem.de/rss.php?feed=RSS2.0"),
    HEISE("heise", "heise online", "https://www.heise.de/newsticker/heise-atom.xml"),
    NOTEBOOKCHECK("notebookcheck", "Notebookcheck", "https://www.notebookcheck.com/News.37.100.html"),
    PLANETFOSS("planetfoss", "PlanetFOSS", "https://planetfoss.net/de/feed.xml");

    private final String id;
    private final String title;
    private final String feedUrl;

    NewsSource(String id, String title, String feedUrl) {
        this.id = id;
        this.title = title;
        this.feedUrl = feedUrl;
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

    public static NewsSource fromId(String id) {
        for (NewsSource source : values()) {
            if (source.id.equals(id)) {
                return source;
            }
        }
        return GOLEM;
    }
}
