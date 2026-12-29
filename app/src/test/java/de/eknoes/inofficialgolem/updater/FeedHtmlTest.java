package de.eknoes.inofficialgolem.updater;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class FeedHtmlTest {
    @Test
    public void extractsOgImageIndependentOfAttributeOrder() {
        String html = "<meta content=\"https://cdn.example.com/image.jpg?a=1&amp;b=2\" property=\"og:image\">";

        String image = FeedHtml.extractOgImage(html, "https://example.com/article");

        assertEquals("https://cdn.example.com/image.jpg?a=1&b=2", image);
    }

    @Test
    public void resolvesRelativeImageAgainstArticleUrl() {
        String html = "<meta property=\"og:image\" content=\"/images/teaser.jpg\">";

        String image = FeedHtml.extractOgImage(html, "https://example.com/news/article");

        assertEquals("https://example.com/images/teaser.jpg", image);
    }

    @Test
    public void supportsProtocolRelativeTwitterImage() {
        String html = "<meta name=\"twitter:image\" content=\"//cdn.example.com/teaser.png\">";

        String image = FeedHtml.extractOgImage(html, "https://example.com/article");

        assertEquals("https://cdn.example.com/teaser.png", image);
    }

    @Test
    public void upgradesCleartextImageUrl() {
        String image = FeedHtml.normalizeImageUrl(
                "http://cdn.example.com/teaser.png", "https://example.com/article");

        assertEquals("https://cdn.example.com/teaser.png", image);
    }

    @Test
    public void rejectsRelativeUrlWithoutBase() {
        assertNull(FeedHtml.normalizeImageUrl("/teaser.png", null));
    }
}
