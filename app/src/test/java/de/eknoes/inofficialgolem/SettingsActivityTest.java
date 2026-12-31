package de.eknoes.inofficialgolem;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import androidx.preference.PreferenceScreen;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SettingsActivityTest {
    @Test
    public void infoSubmenuOpensAndBackRestoresMainSettings() {
        SettingsActivity activity = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        activity.getSupportFragmentManager().executePendingTransactions();
        SettingsActivity.SettingsFragment initial =
                (SettingsActivity.SettingsFragment) activity.getSupportFragmentManager()
                        .findFragmentById(R.id.settings);
        assertNotNull(initial);
        PreferenceScreen info = initial.findPreference("info_menu");
        assertNotNull(info);

        assertTrue(initial.onPreferenceTreeClick(info));
        activity.getSupportFragmentManager().executePendingTransactions();
        SettingsActivity.SettingsFragment nested =
                (SettingsActivity.SettingsFragment) activity.getSupportFragmentManager()
                        .findFragmentById(R.id.settings);
        assertNotNull(nested);
        assertNotNull(nested.findPreference("privacy"));
        assertNull(nested.findPreference("card_style"));

        activity.getOnBackPressedDispatcher().onBackPressed();
        activity.getSupportFragmentManager().executePendingTransactions();
        assertSame(initial, activity.getSupportFragmentManager().findFragmentById(R.id.settings));

        assertTrue(initial.onPreferenceTreeClick(info));
        activity.getSupportFragmentManager().executePendingTransactions();
        assertTrue(activity.onSupportNavigateUp());
        activity.getSupportFragmentManager().executePendingTransactions();
        assertSame(initial, activity.getSupportFragmentManager().findFragmentById(R.id.settings));
    }
}
