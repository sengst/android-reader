package de.eknoes.inofficialgolem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

/** Eigene Übersicht mit den Impressums-Links aller unterstützten Nachrichtenquellen. */
public class ImprintsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_imprints);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ListView listView = findViewById(R.id.imprintList);
        ArrayAdapter<NewsSource> adapter = new ArrayAdapter<NewsSource>(
                this, R.layout.imprint_item, NewsSource.values()) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                View view = convertView;
                if (view == null) {
                    view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.imprint_item, parent, false);
                }
                NewsSource source = getItem(position);
                TextView title = view.findViewById(R.id.imprintTitle);
                TextView url = view.findViewById(R.id.imprintUrl);
                title.setText(source.getTitle());
                url.setText(source.getImprintUrl());
                return view;
            }
        };
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            NewsSource source = adapter.getItem(position);
            Intent intent = new Intent(this, ArticleView.class);
            intent.setData(Uri.parse(source.getImprintUrl()));
            intent.putExtra(ArticleFragment.FORCE_WEBVIEW, true);
            intent.putExtra(ArticleFragment.NO_ARTICLE, true);
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
