package de.eknoes.inofficialgolem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SourcePreferencesTest {
    @Test
    public void defaultsAreTheFourLegacySources() {
        assertEquals(Arrays.asList("golem", "heise", "notebookcheck", "planetfoss"), ids(null));
        assertEquals(Arrays.asList("golem", "heise", "notebookcheck", "planetfoss"),
                ids(Collections.emptySet()));
        assertEquals(Arrays.asList("golem", "heise", "notebookcheck", "planetfoss"),
                ids(Collections.singleton("unknown")));
    }

    @Test
    public void selectionUsesStableEnumOrderInsteadOfSetOrder() {
        Set<String> selected = new HashSet<>(Arrays.asList("basicthinking", "t3n", "golem"));
        assertEquals(Arrays.asList("golem", "t3n", "basicthinking"), ids(selected));
    }

    @Test
    public void allSourceIdsRoundtrip() {
        for (NewsSource source : NewsSource.values()) {
            assertEquals(source, NewsSource.fromId(source.getId()));
        }
        assertEquals(10, NewsSource.values().length);
    }

    @Test
    public void newWebHostsAreInternalAndExternalHostsAreNot() {
        assertTrue(NewsSource.isNewsHost("futurezone.at"));
        assertTrue(NewsSource.isNewsHost("www.computerbase.de"));
        assertTrue(NewsSource.isNewsHost("pro.t3n.de"));
        assertTrue(NewsSource.isNewsHost("winfuture.de"));
        assertTrue(NewsSource.isNewsHost("www.netzwelt.de"));
        assertTrue(NewsSource.isNewsHost("www.basicthinking.de"));
        assertFalse(NewsSource.isNewsHost("example.com"));
        assertFalse(NewsSource.isNewsHost(null));
    }

    @Test
    public void everySourceHasHttpsImprintOnAKnownHost() throws Exception {
        for (NewsSource source : NewsSource.values()) {
            String imprint = source.getImprintUrl();
            assertTrue(imprint.startsWith("https://"));
            String host = java.net.URI.create(imprint).getHost();
            assertTrue(source.getTitle() + " host: " + host, source.handlesHost(host));
        }
    }

    @Test
    public void everySourceHasHttpsHomepageOnAKnownHost() {
        for (NewsSource source : NewsSource.values()) {
            String homepage = source.getHomepageUrl();
            assertTrue(homepage.startsWith("https://"));
            String host = java.net.URI.create(homepage).getHost();
            assertTrue(source.getTitle() + " host: " + host, source.handlesHost(host));
        }
    }

    @Test
    public void everySourceHasAppearanceResources() {
        for (NewsSource source : NewsSource.values()) {
            assertTrue(source.getTitle() + " accent", source.getAccentColorResId() != 0);
            assertTrue(source.getTitle() + " logo", source.getLogoResId() != 0);
        }
    }

    @Test
    public void basicThinkingUsesTheCurrentImprintPage() {
        assertEquals("https://www.basicthinking.de/blog/imprint/",
                NewsSource.BASICTHINKING.getImprintUrl());
    }

    @Test
    public void customSourceOrderIsAppliedAndNewSourcesAppend() {
        Set<String> selected = new HashSet<>(Arrays.asList("golem", "heise", "planetfoss", "t3n"));
        assertEquals(Arrays.asList("planetfoss", "golem", "t3n", "heise"),
                ids(selected, "planetfoss,golem,t3n,heise"));
        assertEquals(Arrays.asList("planetfoss", "golem", "heise", "t3n"),
                ids(selected, "planetfoss,golem"));
    }

    @Test
    public void invalidAndDuplicateOrderIdsAreIgnored() {
        Set<String> selected = new HashSet<>(Arrays.asList("golem", "heise", "planetfoss"));
        assertEquals(Arrays.asList("heise", "golem", "planetfoss"),
                ids(selected, "unknown,heise,heise,golem"));
    }

    @Test
    public void serializedSourceOrderRoundtrip() {
        List<NewsSource> sources = Arrays.asList(
                NewsSource.PLANETFOSS, NewsSource.GOLEM, NewsSource.HEISE);
        String order = SourcePreferences.serializeSourceOrder(sources);
        assertEquals("planetfoss,golem,heise", order);
        Set<String> selected = new HashSet<>(Arrays.asList("golem", "heise", "planetfoss"));
        assertEquals(Arrays.asList("planetfoss", "golem", "heise"), ids(selected, order));
    }

    private static List<String> ids(Set<String> selected) {
        return ids(selected, null);
    }

    private static List<String> ids(Set<String> selected, String order) {
        return SourcePreferences.selectSources(selected, order).stream()
                .map(NewsSource::getId)
                .collect(Collectors.toList());
    }
}
