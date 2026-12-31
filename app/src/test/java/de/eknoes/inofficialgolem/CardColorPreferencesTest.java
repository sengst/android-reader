package de.eknoes.inofficialgolem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class CardColorPreferencesTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        clearCardColors();
    }

    @After
    public void tearDown() {
        clearCardColors();
    }

    @Test
    public void defaultsMatchClassicColorRoles() {
        assertEquals(ContextCompat.getColor(context, R.color.colorSurface),
                SourcePreferences.getCardBackgroundColor(context));
        assertEquals(ContextCompat.getColor(context, R.color.colorOnSurface),
                SourcePreferences.getCardTextColor(context));
        assertFalse(SourcePreferences.hasCustomCardBackgroundColor(context));
        assertFalse(SourcePreferences.hasCustomCardTextColor(context));
    }

    @Test
    public void customColorsRoundtripAndReset() {
        SourcePreferences.saveCardBackgroundColor(context, 0xFF123456);
        SourcePreferences.saveCardTextColor(context, 0xFFFEDCBA);
        assertEquals(0xFF123456, SourcePreferences.getCardBackgroundColor(context));
        assertEquals(0xFFFEDCBA, SourcePreferences.getCardTextColor(context));
        assertTrue(SourcePreferences.hasCustomCardBackgroundColor(context));
        assertTrue(SourcePreferences.hasCustomCardTextColor(context));

        SourcePreferences.resetCardBackgroundColor(context);
        SourcePreferences.resetCardTextColor(context);
        assertFalse(SourcePreferences.hasCustomCardBackgroundColor(context));
        assertFalse(SourcePreferences.hasCustomCardTextColor(context));
        assertEquals(ContextCompat.getColor(context, R.color.colorSurface),
                SourcePreferences.getCardBackgroundColor(context));
        assertEquals(ContextCompat.getColor(context, R.color.colorOnSurface),
                SourcePreferences.getCardTextColor(context));
    }

    private void clearCardColors() {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .remove(SourcePreferences.CARD_BACKGROUND_COLOR)
                .remove(SourcePreferences.CARD_TEXT_COLOR)
                .commit();
    }
}
