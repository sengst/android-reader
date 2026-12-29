package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import de.eknoes.inofficialgolem.NewsSource;
import org.junit.Test;

public class AdFilterTest {
    @Test
    public void heisePlusIsHiddenByDefault() {
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise+ | Exklusivbericht", null, null));
        assertTrue(AdFilter.isAd(NewsSource.HEISE, "heise+ | Exklusivbericht", null, null, false));
    }

    @Test
    public void heisePlusCanBeShown() {
        assertFalse(AdFilter.isAd(
                NewsSource.HEISE, "heise+ | Exklusivbericht", null, null, true));
        assertFalse(AdFilter.isAd(
                NewsSource.HEISE, null, "HEISE+ | EXKLUSIVBERICHT", null, true));
    }

    @Test
    public void showHeisePlusDoesNotDisableOtherAdFilters() {
        assertTrue(AdFilter.isAd(
                NewsSource.HEISE, "heise+ | Werbung: Sonderveröffentlichung", null, null, true));
        assertTrue(AdFilter.isAd(
                NewsSource.HEISE, "heise-Angebot: iX-Workshop", null, null, true));
    }

    @Test
    public void otherSourcesAreNotAffectedByHeisePlusSetting() {
        assertTrue(AdFilter.isAd(
                NewsSource.NOTEBOOKCHECK, "Sponsored Post", null, null, true));
        assertFalse(AdFilter.isAd(
                NewsSource.GOLEM, "Normaler Artikel", null, null, true));
    }
}
