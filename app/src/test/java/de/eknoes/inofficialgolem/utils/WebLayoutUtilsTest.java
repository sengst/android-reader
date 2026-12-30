package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class WebLayoutUtilsTest {
    private static final String PHONE_UA = "Mozilla/5.0 (Linux; Android 14; Pixel 8) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.1.2 Mobile Safari/537.36";
    private static final String TABLET_UA = "Mozilla/5.0 (Linux; Android 14; Tablet) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.1.2 Safari/537.36";

    @Test
    public void systemPreservesDefaultUserAgentAndViewport() {
        assertEquals(PHONE_UA, WebLayoutUtils.userAgentFor(WebLayoutUtils.SYSTEM, PHONE_UA));
        assertFalse(WebLayoutUtils.useWideViewPortFor(WebLayoutUtils.SYSTEM));
        assertFalse(WebLayoutUtils.loadWithOverviewModeFor(WebLayoutUtils.SYSTEM));
    }

    @Test
    public void desktopUsesDesktopPlatformAndCurrentChromeVersion() {
        String userAgent = WebLayoutUtils.userAgentFor(WebLayoutUtils.DESKTOP, PHONE_UA);
        assertTrue(userAgent.contains("Windows NT 10.0; Win64; x64"));
        assertTrue(userAgent.contains("Chrome/120.0.1.2"));
        assertFalse(userAgent.contains("Mobile"));
        assertTrue(WebLayoutUtils.useWideViewPortFor(WebLayoutUtils.DESKTOP));
        assertTrue(WebLayoutUtils.loadWithOverviewModeFor(WebLayoutUtils.DESKTOP));
    }

    @Test
    public void mobileAlsoCoversTabletsWithoutMobileToken() {
        assertEquals(PHONE_UA, WebLayoutUtils.userAgentFor(WebLayoutUtils.MOBILE, PHONE_UA));
        String tabletUserAgent = WebLayoutUtils.userAgentFor(WebLayoutUtils.MOBILE, TABLET_UA);
        assertTrue(tabletUserAgent.contains(" Mobile Safari/"));
        assertFalse(WebLayoutUtils.useWideViewPortFor(WebLayoutUtils.MOBILE));
        assertFalse(WebLayoutUtils.loadWithOverviewModeFor(WebLayoutUtils.MOBILE));
    }

    @Test
    public void unknownValueFallsBackToSystem() {
        assertEquals(WebLayoutUtils.SYSTEM, WebLayoutUtils.normalize("unknown"));
        assertEquals(PHONE_UA, WebLayoutUtils.userAgentFor("unknown", PHONE_UA));
    }
}
