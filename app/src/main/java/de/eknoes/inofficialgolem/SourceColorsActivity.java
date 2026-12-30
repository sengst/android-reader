package de.eknoes.inofficialgolem;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.eknoes.inofficialgolem.utils.SourceColorUtils;

/** Verwaltet optionale, quellenbezogene Hintergrundfarben mit direkter Hex-Eingabe. */
public class SourceColorsActivity extends AppCompatActivity {
    private static final int[] PRESET_COLORS = {
            0xFF5C1F0B, 0xFF14315B, 0xFF8A091A, 0xFF2A1765,
            0xFF042D3A, 0xFF18355F, 0xFF4A1114, 0xFF10243E,
            0xFF11367E, 0xFF0A2138, 0xFF201A17, 0xFFFFFFFF
    };

    private final List<NewsSource> sources = new ArrayList<>();
    private ArrayAdapter<NewsSource> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_source_colors);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sources.addAll(Arrays.asList(NewsSource.values()));
        ListView listView = findViewById(R.id.sourceColorList);
        adapter = new ArrayAdapter<NewsSource>(this, R.layout.source_color_item, sources) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.source_color_item, parent, false);
                }
                NewsSource source = getItem(position);
                int color = SourcePreferences.getSourceColor(SourceColorsActivity.this, source);
                ImageView logo = view.findViewById(R.id.sourceColorLogo);
                TextView title = view.findViewById(R.id.sourceColorTitle);
                TextView value = view.findViewById(R.id.sourceColorValue);
                Button swatch = view.findViewById(R.id.sourceColorSwatch);

                logo.setImageResource(source.getLogoResId());
                title.setText(source.getTitle());
                value.setText(SourceColorUtils.formatHexColor(color));
                swatch.setBackground(createSwatchBackground(color));
                swatch.setTextColor(SourceColorUtils.readableTextColor(color));
                swatch.setContentDescription(getString(R.string.source_color_change_description,
                        source.getTitle(), SourceColorUtils.formatHexColor(color)));
                swatch.setOnClickListener(v -> showColorPicker(source));
                return view;
            }
        };
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) ->
                showColorPicker(sources.get(position)));
    }

    private void showColorPicker(NewsSource source) {
        int currentColor = SourcePreferences.getSourceColor(this, source);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(20);
        content.setPadding(padding, padding / 2, padding, padding);

        TextView hint = new TextView(this);
        hint.setText(R.string.source_color_dialog_hint);
        content.addView(hint);

        EditText input = new EditText(this);
        input.setSingleLine();
        input.setHint("#RRGGBB");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        input.setText(SourceColorUtils.formatHexColor(currentColor));
        input.setSelection(input.getText().length());
        content.addView(input);

        GridLayout presets = new GridLayout(this);
        presets.setColumnCount(4);
        for (int preset : PRESET_COLORS) {
            Button swatch = new Button(this);
            swatch.setText("Aa");
            swatch.setTextColor(SourceColorUtils.readableTextColor(preset));
            swatch.setBackground(createSwatchBackground(preset));
            swatch.setContentDescription(SourceColorUtils.formatHexColor(preset));
            swatch.setMinWidth(0);
            swatch.setMinHeight(0);
            swatch.setPadding(0, 0, 0, 0);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dp(52);
            params.height = dp(48);
            params.setMargins(dp(4), dp(4), dp(4), dp(4));
            swatch.setLayoutParams(params);
            swatch.setOnClickListener(v ->
                    input.setText(SourceColorUtils.formatHexColor(preset)));
            presets.addView(swatch);
        }
        content.addView(presets);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.source_color_dialog_title, source.getTitle()))
                .setView(scrollView)
                .setPositiveButton(R.string.source_color_apply, null)
                .setNeutralButton(R.string.source_color_default, (d, which) -> {
                    SourcePreferences.resetSourceColor(this, source);
                    adapter.notifyDataSetChanged();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    Integer color = SourceColorUtils.parseHexColor(input.getText().toString());
                    if (color == null) {
                        input.setError(getString(R.string.source_color_invalid));
                        return;
                    }
                    SourcePreferences.saveSourceColor(this, source, color);
                    adapter.notifyDataSetChanged();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private GradientDrawable createSwatchBackground(int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(8));
        background.setStroke(dp(1), ContextCompat.getColor(this, R.color.colorOutline));
        return background;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

}
