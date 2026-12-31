package de.eknoes.inofficialgolem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.eknoes.inofficialgolem.utils.SourceColorUtils;

/** Verwaltet optionale quellenbezogene Hintergrundfarben mit dem visuellen Farbpicker. */
public class SourceColorsActivity extends AppCompatActivity {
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
                value.setText(SourcePreferences.hasCustomSourceColor(SourceColorsActivity.this, source)
                        ? R.string.color_custom : R.string.source_color_default);
                swatch.setBackground(ColorPickerView.createSwatchDrawable(
                        SourceColorsActivity.this, color));
                swatch.setTextColor(SourceColorUtils.readableTextColor(color));
                swatch.setContentDescription(getString(
                        R.string.source_color_change_description, source.getTitle()));
                swatch.setOnClickListener(v -> showColorPicker(source));
                return view;
            }
        };
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) ->
                showColorPicker(sources.get(position)));
    }

    private void showColorPicker(NewsSource source) {
        new ColorPickerDialog(this,
                getString(R.string.source_color_dialog_title, source.getTitle()),
                SourcePreferences.getSourceColor(this, source),
                getString(R.string.source_color_default),
                () -> {
                    SourcePreferences.resetSourceColor(this, source);
                    adapter.notifyDataSetChanged();
                },
                color -> {
                    SourcePreferences.saveSourceColor(this, source, color);
                    adapter.notifyDataSetChanged();
                }).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
