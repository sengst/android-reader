package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class ShareTextUtilsTest {
    @Test
    public void missingSubheadingDoesNotProduceNullPrefix() {
        String text = ShareTextUtils.buildArticleShareText(
                null, "Artikel Titel", "https://example.org/artikel");

        assertEquals("Artikel Titel - https://example.org/artikel", text);
        assertFalse(text.startsWith("null"));
    }

    @Test
    public void completeTextKeepsSubheading() {
        assertEquals("Kategorie: Artikel Titel - https://example.org/artikel",
                ShareTextUtils.buildArticleShareText(
                        "Kategorie", "Artikel Titel", "https://example.org/artikel"));
    }

    @Test
    public void missingArticleFallsBackToLink() {
        assertEquals("https://example.org/artikel",
                ShareTextUtils.buildArticleShareText(null, null, "https://example.org/artikel"));
    }

    @Test
    public void blankValuesDoNotCreateSeparators() {
        assertEquals("Artikel Titel",
                ShareTextUtils.buildArticleShareText(" ", " Artikel Titel ", null));
        assertEquals("", ShareTextUtils.buildArticleShareText(null, " ", null));
    }
}
