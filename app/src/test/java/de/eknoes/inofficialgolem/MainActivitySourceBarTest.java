package de.eknoes.inofficialgolem;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.os.Looper;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.AppBarLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class MainActivitySourceBarTest {
    private Context context;
    private SharedPreferences preferences;
    private ActivityController<MainActivity> controller;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
        preferences.edit().remove(SourcePreferences.SOURCE_BAR_STYLE).commit();
    }

    @After
    public void tearDown() {
        if (controller != null) {
            controller.stop().destroy();
            controller = null;
        }
        preferences.edit().remove(SourcePreferences.SOURCE_BAR_STYLE).commit();
    }

    @Test
    public void preferenceChangeUpdatesAndRestoresVisibleBackground() {
        controller = Robolectric.buildActivity(MainActivity.class).create().start();
        MainActivity activity = controller.get();
        AppBarLayout appBar = activity.findViewById(R.id.sourceAppBar);
        int legacy = ContextCompat.getColor(context, R.color.appBarBackground);
        int material3 = ContextCompat.getColor(context, R.color.source_bar_m3_background);
        assertNotEquals(legacy, material3);
        assertEquals(legacy, currentBackground(appBar));

        preferences.edit().putString(
                SourcePreferences.SOURCE_BAR_STYLE, SourcePreferences.SOURCE_BAR_M3).commit();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(material3, currentBackground(appBar));

        preferences.edit().putString(
                SourcePreferences.SOURCE_BAR_STYLE, SourcePreferences.SOURCE_BAR_LEGACY).commit();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(legacy, currentBackground(appBar));
    }

    private static int currentBackground(AppBarLayout appBar) {
        return ((ColorDrawable) appBar.getBackground()).getColor();
    }
}
