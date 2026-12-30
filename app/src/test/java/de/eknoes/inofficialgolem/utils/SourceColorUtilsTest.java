package de.eknoes.inofficialgolem.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SourceColorUtilsTest {
    @Test
    public void parsesAndFormatsOpaqueHexColors() {
        assertEquals(Integer.valueOf(0xFF2A1765), SourceColorUtils.parseHexColor("#2A1765"));
        assertEquals(Integer.valueOf(0xFF2A1765), SourceColorUtils.parseHexColor("2a1765"));
        assertEquals("#2A1765", SourceColorUtils.formatHexColor(0xFF2A1765));
        assertEquals("#FFFFFF", SourceColorUtils.formatHexColor(0xFFFFFFFF));
    }

    @Test
    public void rejectsInvalidHexColors() {
        assertNull(SourceColorUtils.parseHexColor(null));
        assertNull(SourceColorUtils.parseHexColor("#12"));
        assertNull(SourceColorUtils.parseHexColor("#GG0000"));
        assertNull(SourceColorUtils.parseHexColor("#11223344"));
    }

    @Test
    public void computesContrastAndReadableTextColor() {
        assertEquals(21.0, SourceColorUtils.contrastRatio(0xFF000000, 0xFFFFFFFF), 0.001);
        assertEquals(SourceColorUtils.DARK_TEXT, SourceColorUtils.readableTextColor(0xFFFFFFFF));
        assertEquals(SourceColorUtils.LIGHT_TEXT, SourceColorUtils.readableTextColor(0xFF2A1765));
        assertTrue(SourceColorUtils.contrastRatio(0xFF2A1765, SourceColorUtils.LIGHT_TEXT) >= 4.5);
    }

    @Test
    public void defaultAndMidToneBackgroundsRemainReadable() {
        int[] backgrounds = {
                0xFF5C1F0B, 0xFF14315B, 0xFF8A091A, 0xFF2A1765, 0xFF042D3A,
                0xFF18355F, 0xFF4A1114, 0xFF10243E, 0xFF11367E, 0xFF0A2138,
                0xFF308C65, 0xFFFFFFFF, 0xFF000000
        };
        for (int background : backgrounds) {
            int text = SourceColorUtils.readableTextColor(background);
            assertTrue(SourceColorUtils.contrastRatio(background, text) >= 4.5);
        }
    }
}
