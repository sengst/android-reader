package de.eknoes.inofficialgolem;

import android.content.Context;
import android.content.DialogInterface;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

/** AlertDialog mit dem gemeinsamen visuellen HSV-Farbpicker. */
public class ColorPickerDialog extends AlertDialog {
    public interface OnColorSelectedListener {
        void onColorSelected(int color);
    }

    public ColorPickerDialog(@NonNull Context context, @NonNull CharSequence title,
                             int initialColor, @Nullable CharSequence resetText,
                             @Nullable Runnable onReset,
                             @NonNull OnColorSelectedListener listener) {
        super(context);
        ColorPickerView picker = new ColorPickerView(context);
        picker.setColor(initialColor);

        ScrollView scrollView = new ScrollView(context);
        int padding = Math.round(20 * context.getResources().getDisplayMetrics().density);
        scrollView.setPadding(padding, padding / 2, padding, padding);
        scrollView.addView(picker);

        setTitle(title);
        setView(scrollView);
        setButton(BUTTON_POSITIVE, context.getString(R.string.source_color_apply),
                (dialog, which) -> listener.onColorSelected(picker.getColor()));
        setButton(BUTTON_NEGATIVE, context.getString(android.R.string.cancel),
                (DialogInterface.OnClickListener) null);
        if (onReset != null) {
            setButton(BUTTON_NEUTRAL, resetText, (dialog, which) -> onReset.run());
        }
    }
}
