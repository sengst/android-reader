package de.eknoes.inofficialgolem;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import de.eknoes.inofficialgolem.utils.SourceColorUtils;

/** Visueller HSV-Farbpicker ohne Hex-Eingabe, mit zugänglichen Schiebereglern. */
public class ColorPickerView extends LinearLayout {
    private final float[] hsv = new float[3];
    private final TextView preview;
    private final SeekBar hueSeekBar;
    private final SeekBar saturationSeekBar;
    private final SeekBar brightnessSeekBar;
    private boolean updating;

    public ColorPickerView(Context context) {
        this(context, null);
    }

    public ColorPickerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setPadding(dp(4), dp(4), dp(4), dp(4));

        preview = new TextView(context);
        preview.setText("Aa");
        preview.setTextSize(24);
        preview.setGravity(Gravity.CENTER);
        preview.setContentDescription(context.getString(R.string.color_picker_preview));
        LayoutParams previewParams = new LayoutParams(LayoutParams.MATCH_PARENT, dp(64));
        previewParams.setMargins(0, 0, 0, dp(12));
        addView(preview, previewParams);

        hueSeekBar = addSlider(R.string.color_picker_hue, 360);
        saturationSeekBar = addSlider(R.string.color_picker_saturation, 100);
        brightnessSeekBar = addSlider(R.string.color_picker_brightness, 100);
        setColor(Color.BLACK);
    }

    private SeekBar addSlider(int labelResource, int maximum) {
        TextView label = new TextView(getContext());
        label.setText(labelResource);
        label.setTextSize(14);
        addView(label);

        SeekBar seekBar = new SeekBar(getContext());
        seekBar.setMax(maximum);
        seekBar.setContentDescription(label.getText());
        LayoutParams params = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        addView(seekBar, params);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!updating) {
                    hsv[0] = hueSeekBar.getProgress();
                    hsv[1] = saturationSeekBar.getProgress() / 100.0f;
                    hsv[2] = brightnessSeekBar.getProgress() / 100.0f;
                    updatePicker();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
        return seekBar;
    }

    public void setColor(int color) {
        Color.colorToHSV(color | 0xFF000000, hsv);
        updating = true;
        hueSeekBar.setProgress(Math.round(hsv[0]));
        saturationSeekBar.setProgress(Math.round(hsv[1] * 100));
        brightnessSeekBar.setProgress(Math.round(hsv[2] * 100));
        updating = false;
        updatePicker();
    }

    public int getColor() {
        return 0xFF000000 | (Color.HSVToColor(
                new float[]{normalizedHue(), hsv[1], hsv[2]}) & 0xFFFFFF);
    }

    private float normalizedHue() {
        return hsv[0] >= 360 ? 0 : hsv[0];
    }

    private void updatePicker() {
        int color = getColor();
        preview.setBackground(createSwatchDrawable(getContext(), color));
        preview.setTextColor(SourceColorUtils.readableTextColor(color));

        hueSeekBar.setProgressDrawable(createGradient(new int[]{
                0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
                0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
        }));
        saturationSeekBar.setProgressDrawable(createGradient(new int[]{
                Color.HSVToColor(new float[]{normalizedHue(), 0, hsv[2]}),
                Color.HSVToColor(new float[]{normalizedHue(), 1, hsv[2]})
        }));
        brightnessSeekBar.setProgressDrawable(createGradient(new int[]{
                Color.HSVToColor(new float[]{normalizedHue(), hsv[1], 0}),
                Color.HSVToColor(new float[]{normalizedHue(), hsv[1], 1})
        }));

        hueSeekBar.setContentDescription(getContext().getString(
                R.string.color_picker_hue_value, Math.round(hsv[0])));
        saturationSeekBar.setContentDescription(getContext().getString(
                R.string.color_picker_saturation_value, Math.round(hsv[1] * 100)));
        brightnessSeekBar.setContentDescription(getContext().getString(
                R.string.color_picker_brightness_value, Math.round(hsv[2] * 100)));
    }

    private GradientDrawable createGradient(int[] colors) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, colors);
        drawable.setCornerRadius(dp(8));
        return drawable;
    }

    public static GradientDrawable createSwatchDrawable(Context context, int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color | 0xFF000000);
        drawable.setCornerRadius(dp(context, 8));
        drawable.setStroke(dp(context, 1),
                ContextCompat.getColor(context, R.color.colorOutline));
        return drawable;
    }

    private int dp(int value) {
        return dp(getContext(), value);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
