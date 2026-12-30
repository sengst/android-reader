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
import java.util.Collections;
import java.util.List;

/** Ermöglicht eine tastatur- und screenreaderfreundliche Sortierung der Quellen-Tabs. */
public class SourceOrderActivity extends AppCompatActivity {
    private final List<NewsSource> sources = new ArrayList<>();
    private ArrayAdapter<NewsSource> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_source_order);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        sources.addAll(SourcePreferences.getEnabledSources(this));
        ListView listView = findViewById(R.id.sourceOrderList);
        adapter = new ArrayAdapter<NewsSource>(this, R.layout.source_order_item, sources) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.source_order_item, parent, false);
                }
                NewsSource source = getItem(position);
                ImageView logo = view.findViewById(R.id.sourceOrderLogo);
                TextView title = view.findViewById(R.id.sourceOrderTitle);
                Button up = view.findViewById(R.id.sourceMoveUp);
                Button down = view.findViewById(R.id.sourceMoveDown);

                logo.setImageResource(source.getLogoResId());
                title.setText(source.getTitle());
                up.setEnabled(position > 0);
                down.setEnabled(position < sources.size() - 1);
                up.setAlpha(position > 0 ? 1.0f : 0.38f);
                down.setAlpha(position < sources.size() - 1 ? 1.0f : 0.38f);
                up.setContentDescription(getString(R.string.move_source_up, source.getTitle()));
                down.setContentDescription(getString(R.string.move_source_down, source.getTitle()));
                up.setOnClickListener(v -> move(position, -1));
                down.setOnClickListener(v -> move(position, 1));
                return view;
            }
        };
        listView.setAdapter(adapter);
    }

    private void move(int position, int offset) {
        int target = position + offset;
        if (target < 0 || target >= sources.size()) {
            return;
        }
        Collections.swap(sources, position, target);
        SourcePreferences.saveSourceOrder(this, sources);
        adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
