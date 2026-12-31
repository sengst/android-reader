package de.eknoes.inofficialgolem;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ColorPickerViewTest {
    @Test
    public void primaryColorsRoundtrip() {
        Context context = RuntimeEnvironment.getApplication();
        ColorPickerView picker = new ColorPickerView(context);
        int[] colors = {0xFF000000, 0xFFFFFFFF, 0xFFFF0000, 0xFF00FF00, 0xFF0000FF};
        for (int color : colors) {
            picker.setColor(color);
            assertEquals(color, picker.getColor());
        }
    }

    @Test
    public void accessibleSlidersSelectColorAndReportValues() {
        Context context = RuntimeEnvironment.getApplication();
        ColorPickerView picker = new ColorPickerView(context);
        List<SeekBar> sliders = new ArrayList<>();
        collectSliders(picker, sliders);
        assertEquals(3, sliders.size());
        assertEquals(context.getString(R.string.color_picker_hue_value, 0),
                sliders.get(0).getContentDescription().toString());
        assertEquals(context.getString(R.string.color_picker_saturation_value, 0),
                sliders.get(1).getContentDescription().toString());
        assertEquals(context.getString(R.string.color_picker_brightness_value, 0),
                sliders.get(2).getContentDescription().toString());

        sliders.get(0).setProgress(120);
        sliders.get(1).setProgress(100);
        sliders.get(2).setProgress(100);
        assertEquals(0xFF00FF00, picker.getColor());
        assertEquals(context.getString(R.string.color_picker_hue_value, 120),
                sliders.get(0).getContentDescription().toString());
        assertEquals(context.getString(R.string.color_picker_saturation_value, 100),
                sliders.get(1).getContentDescription().toString());
        assertEquals(context.getString(R.string.color_picker_brightness_value, 100),
                sliders.get(2).getContentDescription().toString());

        sliders.get(0).setProgress(360);
        assertEquals(0xFFFF0000, picker.getColor());
        assertEquals(context.getString(R.string.color_picker_hue_value, 360),
                sliders.get(0).getContentDescription().toString());
        sliders.get(1).setProgress(0);
        sliders.get(2).setProgress(50);
        int gray = picker.getColor();
        assertEquals(Color.red(gray), Color.green(gray));
        assertEquals(Color.red(gray), Color.blue(gray));
        sliders.get(2).setProgress(0);
        assertEquals(0xFF000000, picker.getColor());
    }

    private static void collectSliders(View view, List<SeekBar> result) {
        if (view instanceof SeekBar) {
            result.add((SeekBar) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectSliders(group.getChildAt(i), result);
            }
        }
    }
}
