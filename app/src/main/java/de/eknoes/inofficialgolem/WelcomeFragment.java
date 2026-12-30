package de.eknoes.inofficialgolem;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** Begrüßungs- und Aktionsfläche für die Tablet-Detailansicht. */
public class WelcomeFragment extends Fragment {
    public WelcomeFragment() {
        super(R.layout.welcome);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Button storeButton = view.findViewById(R.id.storeBtn);
        Button feedbackButton = view.findViewById(R.id.mailBtn);
        Button layoutButton = view.findViewById(R.id.mobileViewBtn);

        if (storeButton != null) {
            storeButton.setOnClickListener(v -> openStore());
        }
        if (feedbackButton != null) {
            feedbackButton.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/sengst/android-reader/issues"))));
        }
        if (layoutButton != null) {
            layoutButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), ArticleView.class);
                intent.setData(Uri.parse("https://www.golem.de/sonstiges/ansicht/"));
                intent.putExtra(ArticleFragment.FORCE_WEBVIEW, true);
                intent.putExtra(ArticleFragment.NO_ARTICLE, true);
                startActivity(intent);
            });
        }
    }

    private void openStore() {
        String packageName = requireContext().getPackageName();
        Intent storeIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + packageName));
        storeIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            storeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT);
        } else {
            storeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);
        }
        try {
            startActivity(storeIntent);
        } catch (Exception ignored) {
            Intent webIntent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT);
            } else {
                webIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);
            }
            startActivity(webIntent);
        }
    }
}
