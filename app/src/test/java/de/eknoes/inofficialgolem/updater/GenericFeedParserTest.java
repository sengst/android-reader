package de.eknoes.inofficialgolem.updater;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import de.eknoes.inofficialgolem.NewsSource;
import de.eknoes.inofficialgolem.utils.AdFilter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class GenericFeedParserTest {
    @Test
    public void parsesFuturezoneRssAndPaidContent() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><rss xmlns:media=\"http://search.yahoo.com/mrss/\"><channel><item>"
                + "<title>Test aus Futurezone</title><link>https://futurezone.at/test/1</link>"
                + "<description>Für größere Übersicht</description><pubDate>Tue, 29 Dec 2026 15:00:00 +0000</pubDate>"
                + "<category>Science</category><enclosure url=\"https://image.futurezone.at/test.jpg\" type=\"image/jpeg\"/>"
                + "<paid-content>true</paid-content></item></channel></rss>";

        GolemItem item = new GenericFeedParser(NewsSource.FUTUREZONE).parse(xml).get(0);

        assertEquals(NewsSource.FUTUREZONE.getId(), item.getProp(GolemItem.ItemProperties.SOURCE));
        assertEquals("Test aus Futurezone", item.getProp(GolemItem.ItemProperties.TITLE));
        assertEquals("https://futurezone.at/test/1", item.getUrl());
        assertEquals("https://image.futurezone.at/test.jpg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertEquals("Science, Anzeige", item.getProp(GolemItem.ItemProperties.CATEGORIES));
        assertNotEquals("0", item.getProp(GolemItem.ItemProperties.DATE));
        assertTrue(AdFilter.isAd(NewsSource.FUTUREZONE, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, false, item.getUrl()));
    }

    @Test
    public void parsesComputerbaseAtomLinksCategoriesAndImage() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><feed xmlns=\"http://www.w3.org/2005/Atom\"><entry>"
                + "<title>ComputerBase Test</title><link rel=\"alternate\" type=\"text/html\" href=\"https://www.computerbase.de/news/test.1/\"/>"
                + "<published>2026-12-29T20:10:00+01:00</published>"
                + "<summary type=\"html\">&lt;img src=\"https://pics.computerbase.de/test.jpg\"&gt;&lt;p&gt;Teaser&lt;/p&gt;</summary>"
                + "<category term=\"Grafikkarten\"/></entry></feed>";

        GolemItem item = new GenericFeedParser(NewsSource.COMPUTERBASE).parse(xml).get(0);

        assertEquals("https://www.computerbase.de/news/test.1/", item.getUrl());
        assertEquals("Grafikkarten", item.getProp(GolemItem.ItemProperties.CATEGORIES));
        assertEquals("https://pics.computerbase.de/test.jpg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertNotEquals("0", item.getProp(GolemItem.ItemProperties.DATE));
    }

    @Test
    public void parsesT3nPlusAndRemovesTracking() {
        String xml = "<rss><channel><item><title>t3n Pro Test</title>"
                + "<link>https://t3n.de/news/test-1/?utm_source=rss&amp;utm_medium=newsFeed</link>"
                + "<description>Teaser</description><pubDate>Tue, 29 Dec 2026 20:30:00 +0100</pubDate>"
                + "<category>t3npro-ki-artikel</category></item></channel></rss>";

        GolemItem item = new GenericFeedParser(NewsSource.T3N).parse(xml).get(0);

        assertEquals("https://t3n.de/news/test-1/", item.getUrl());
        assertTrue(AdFilter.isAd(NewsSource.T3N, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, false, item.getUrl()));
        assertFalse(AdFilter.isAd(NewsSource.T3N, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, true, item.getUrl()));
    }

    @Test
    public void parsesWinfutureMediaAndAdvertorial() {
        String xml = "<rss xmlns:media=\"http://search.yahoo.com/mrss/\"><channel><item>"
                + "<title>WinFuture Angebot</title><link>https://winfuture.de/news,1.html</link>"
                + "<media:content medium=\"image\" url=\"https://i.wfcdn.de/teaser/1.jpg\"/>"
                + "<description>Teaser</description><pubDate>Wed, 30 Dec 2026 00:29:00 +0100</pubDate>"
                + "<category>Advertorial</category></item></channel></rss>";

        GolemItem item = new GenericFeedParser(NewsSource.WINFUTURE).parse(xml).get(0);

        assertEquals("https://i.wfcdn.de/teaser/1.jpg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertTrue(AdFilter.isAd(NewsSource.WINFUTURE, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, false, item.getUrl()));
    }

    @Test
    public void parsesNetzweltEnclosureAndCommercialPath() {
        String xml = "<rss><channel><item><title>netzwelt Test</title>"
                + "<link>https://www.netzwelt.de/schnaeppchen/1-test.html</link>"
                + "<description>Teaser</description><pubDate>Tue, 29 Dec 2026 17:50:23 +0100</pubDate>"
                + "<enclosure url=\"https://img.netzwelt.de/test.jpeg\" type=\"image/jpeg\"/>"
                + "</item></channel></rss>";

        GolemItem item = new GenericFeedParser(NewsSource.NETZWELT).parse(xml).get(0);

        assertEquals("https://img.netzwelt.de/test.jpeg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertTrue(AdFilter.isAd(NewsSource.NETZWELT, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, false, item.getUrl()));
    }

    @Test
    public void parsesBasicthinkingThumbnailAndAdCategory() {
        String xml = "<rss xmlns:media=\"http://search.yahoo.com/mrss/\"><channel><item>"
                + "<title>BASIC thinking Test</title><link>https://www.basicthinking.de/blog/test/</link>"
                + "<description><![CDATA[<p>Teaser</p>]]></description>"
                + "<pubDate>Tue, 29 Dec 2026 08:46:09 +0000</pubDate><category>Anzeige</category>"
                + "<media:thumbnail url=\"https://www.basicthinking.de/blog/test.jpg\"/>"
                + "</item></channel></rss>";

        List<GolemItem> items = new GenericFeedParser(NewsSource.BASICTHINKING).parse(xml);
        GolemItem item = items.get(0);

        assertEquals(1, items.size());
        assertEquals("https://www.basicthinking.de/blog/test.jpg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertTrue(AdFilter.isAd(NewsSource.BASICTHINKING, item.getProp(GolemItem.ItemProperties.TITLE),
                item.getProp(GolemItem.ItemProperties.CATEGORIES), null, false, false, item.getUrl()));
    }

    @Test
    public void parsesAtomXhtmlWithoutAbortingFeed() {
        String xml = "<feed xmlns=\"http://www.w3.org/2005/Atom\"><entry><title>XHTML Test</title>"
                + "<link rel=\"alternate\" href=\"https://www.computerbase.de/news/xhtml.1/\"/>"
                + "<content type=\"xhtml\"><div xmlns=\"http://www.w3.org/1999/xhtml\">"
                + "<img src=\"https://pics.computerbase.de/xhtml.jpg\"/><p>Teaser</p></div></content>"
                + "<published>2026-12-29T20:10:00+01:00</published></entry></feed>";

        GolemItem item = new GenericFeedParser(NewsSource.COMPUTERBASE).parse(xml).get(0);

        assertEquals("https://pics.computerbase.de/xhtml.jpg", item.getProp(GolemItem.ItemProperties.IMG_URL));
        assertTrue(item.getProp(GolemItem.ItemProperties.TEASER).contains("Teaser"));
    }
}
