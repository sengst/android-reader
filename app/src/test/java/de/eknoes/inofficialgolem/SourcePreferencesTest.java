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
    public void basicThinkingUsesTheCurrentImprintPage() {
        assertEquals("https://www.basicthinking.de/blog/imprint/",
                NewsSource.BASICTHINKING.getImprintUrl());
    }

    private static List<String> ids(Set<String> selected) {
        return SourcePreferences.selectSources(selected).stream()
                .map(NewsSource::getId)
                .collect(Collectors.toList());
    }
}
