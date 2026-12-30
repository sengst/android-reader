package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import de.eknoes.inofficialgolem.NewsSource;
import org.junit.Test;

public class AdFilterTest {
    @Test
    public void golemPlusIsHiddenByDefaultAndCanBeShown() {
        String title = "(g+) Security: Wie KI das Kräfteverhältnis verändert";
        String url = "https://www.golem.de/news/security.html";
        assertTrue(AdFilter.isAd(NewsSource.GOLEM, title, null, null));
        assertTrue(AdFilter.isAd(NewsSource.GOLEM, title, null, null,
                false, false, false, url));
        assertFalse(AdFilter.isAd(NewsSource.GOLEM, title.toUpperCase(), null, null,
                false, false, true, url));
        assertTrue(AdFilter.isAd(NewsSource.GOLEM, "(g+) Werbung: Sonderveröffentlichung", null, null,
                false, false, true, url));
        assertFalse(AdFilter.isAd(NewsSource.GOLEM, "Security: Der G+-Marker im Text", null, null,
                false, false, false, url));
    }

    @Test
    public void golemKarriereweltIsFilteredIndependentlyOfAdPreference() {
        assertTrue(AdFilter.isGolemKarrierewelt(NewsSource.GOLEM,
                "Neues aus der Golem Karrierewelt", null, null, null));
        assertTrue(AdFilter.isGolemKarrierewelt(NewsSource.GOLEM, null, null,
                "<a href=\"https://www.golem.de/specials/golemakademie/\">Karrierewelt</a>", null));
        assertTrue(AdFilter.isGolemKarrierewelt(NewsSource.GOLEM, null, null, null,
                "https://karrierewelt.golem.de/collections/neuheiten"));
        assertFalse(AdFilter.isGolemKarrierewelt(NewsSource.GOLEM,
                "Normaler Artikel", null, null, "https://www.golem.de/news/artikel.html"));
        assertFalse(AdFilter.isGolemKarrierewelt(NewsSource.HEISE,
                "Neues aus der Golem Karrierewelt", null, null, null));
    }

    @Test
    public void heisePlusIsHiddenByDefault() {
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise+ | Exklusivbericht", null, null));
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise+ | Exklusivbericht", null, null, false));
    }

    @Test
    public void heisePlusCanBeShown() {
        assertFalse(AdFilter.isAd(NewsSource.HEISE, "heise+ | Exklusivbericht", null, null, true));
        assertFalse(AdFilter.isAd(NewsSource.HEISE, null, "HEISE+ | EXKLUSIVBERICHT", null, true));
    }

    @Test
    public void showHeisePlusDoesNotDisableOtherAdFilters() {
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise+ | Werbung: Sonderveröffentlichung", null, null, true));
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise-Angebot: iX-Workshop", null, null, true));
    }

    @Test
    public void futurezoneUsesPaidCategoryAndTitleMarker() {
        assertTrue(AdFilter.isAd(NewsSource.FUTUREZONE, "Gesponserter Beitrag", "Science, Anzeige", null,
                false, false, "https://futurezone.at/artikel"));
        assertTrue(AdFilter.isAd(NewsSource.FUTUREZONE, "[Anzeige] Neuer Tarif", "Produkte", null,
                false, false, "https://futurezone.at/artikel"));
        assertFalse(AdFilter.isAd(NewsSource.FUTUREZONE, "Neuer Samsung-Bildsensor", "Produkte", null,
                false, false, "https://futurezone.at/artikel"));
    }

    @Test
    public void computerbaseFiltersAdsButNotEditorialAdvertisingTopic() {
        assertTrue(AdFilter.isAd(NewsSource.COMPUTERBASE, "[Anzeige] Grafikcarte", "Grafikkarten", null,
                false, false, "https://www.computerbase.de/artikel"));
        assertTrue(AdFilter.isAd(NewsSource.COMPUTERBASE, "Kooperation", "Advertorial", null,
                false, false, "https://www.computerbase.de/artikel"));
        assertFalse(AdFilter.isAd(NewsSource.COMPUTERBASE, "YouTube zeigt mehr Werbung", "Internet, Werbung", null,
                false, false, "https://www.computerbase.de/artikel"));
    }

    @Test
    public void t3nPlusIsHiddenByDefaultAndCanBeShown() {
        String categories = "dots, ki-assistent, t3npro-ki-artikel";
        assertTrue(AdFilter.isAd(NewsSource.T3N, "OpenAIs KI-Assistent Dots", categories, null,
                false, false, "https://t3n.de/news/dots"));
        assertFalse(AdFilter.isAd(NewsSource.T3N, "OpenAIs KI-Assistent Dots", categories, null,
                false, true, "https://t3n.de/news/dots"));
        assertTrue(AdFilter.isAd(NewsSource.T3N, "OpenAIs KI-Assistent Dots", categories + ", Advertorial", null,
                false, true, "https://t3n.de/news/dots"));
        assertTrue(AdFilter.isAd(NewsSource.T3N, "Anderer Pro-Artikel", "t3n-pro", null,
                false, false, "https://t3n.de/news/pro"));
        assertFalse(AdFilter.isAd(NewsSource.T3N, "Windows 3.1 Quellcode", "windows", null,
                false, false, "https://t3n.de/news/windows"));
    }

    @Test
    public void winfutureFiltersDealsWithoutFilteringEditorialAdTopic() {
        assertTrue(AdFilter.isAd(NewsSource.WINFUTURE, "Starke Deals bis Silvester",
                "Schnäppchen, Rabattaktion, Deals, sale", null,
                false, false, "https://winfuture.de/news,1635671.html"));
        assertTrue(AdFilter.isAd(NewsSource.WINFUTURE, "Neues Angebot von Waipu.tv",
                "Streaming, Rabattaktion, Advertorial", null,
                false, false, "https://winfuture.de/news,1619021.html"));
        assertFalse(AdFilter.isAd(NewsSource.WINFUTURE,
                "YouTube Premium Lite Kritik: Trotz Preiserhöhung immer mehr Werbung",
                "Google, Streaming, iOS, Werbung, Youtube", null,
                false, false, "https://winfuture.de/news,163609.html"));
    }

    @Test
    public void netzweltFiltersCommercialPathsAndDealSpecials() {
        assertTrue(AdFilter.isAd(NewsSource.NETZWELT, "Warum das iPhone eine gute Wahl ist", null, null,
                false, false, "https://www.netzwelt.de/schnaeppchen/262635-iphone.html"));
        assertTrue(AdFilter.isAd(NewsSource.NETZWELT, "Notebooksbilliger: Angebote der Woche", null, null,
                false, false, "https://www.netzwelt.de/special/notebooksbilliger/angebote"));
        assertFalse(AdFilter.isAd(NewsSource.NETZWELT, "Windows-11-Kontextmenü verwenden", null, null,
                false, false, "https://www.netzwelt.de/special/windows11/faq/370"));
        assertFalse(AdFilter.isAd(NewsSource.NETZWELT, "Samsung bringt Update", null, null,
                false, false, "https://www.netzwelt.de/news/262615-samsung.html"));
    }

    @Test
    public void basicthinkingUsesExplicitAdCategoryAndKeepsAdfree() {
        assertTrue(AdFilter.isAd(NewsSource.BASICTHINKING, "iPhone-Bildschirmzeit-Code vergessen",
                "Anzeige, TECH, Account", null,
                false, false, "https://www.basicthinking.de/blog/artikel"));
        assertFalse(AdFilter.isAd(NewsSource.BASICTHINKING, "100 Tage mit dem iPhone",
                "TECH, Testbericht, adfree, Apple", null,
                false, false, "https://www.basicthinking.de/blog/artikel"));
    }
}
