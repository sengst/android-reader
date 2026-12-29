package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ListPositionUtilsTest {
    @Test
    public void findsPreferredArticleAfterNewItemsWereInserted() {
        assertEquals(2, ListPositionUtils.resolveArticlePosition(
                Arrays.asList("new", "first", "origin"), "origin", 1));
    }

    @Test
    public void usesFallbackWhenPreferredArticleIsMissing() {
        assertEquals(1, ListPositionUtils.resolveArticlePosition(
                Arrays.asList("first", "second", "third"), "missing", 1));
    }

    @Test
    public void clampsFallbackToListBounds() {
        assertEquals(2, ListPositionUtils.resolveArticlePosition(
                Arrays.asList("first", "second", "third"), null, 99));
        assertEquals(0, ListPositionUtils.resolveArticlePosition(
                Arrays.asList("first", "second", "third"), null, -5));
    }

    @Test
    public void handlesEmptyAndNullLists() {
        assertEquals(0, ListPositionUtils.resolveArticlePosition(
                Collections.emptyList(), "origin", 10));
        assertEquals(0, ListPositionUtils.resolveArticlePosition(null, "origin", 10));
    }

    @Test
    public void usesFirstMatchingArticleUrl() {
        assertEquals(0, ListPositionUtils.resolveArticlePosition(
                Arrays.asList("same", "same"), "same", 1));
    }
}
