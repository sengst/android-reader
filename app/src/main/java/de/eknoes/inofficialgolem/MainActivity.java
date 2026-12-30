package de.eknoes.inofficialgolem;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MainActivity extends AppCompatActivity implements ArticleListFragment.OnArticleSelectedListener {
    private static final String TAG = "MainActivity";
    private static final String CURRENT_ARTICLE = "currentArticle";
    private static final String CURRENT_FORCE_WEBVIEW = "currentForceWebview";
    private static final String CURRENT_TAB = "currentTabId";
    private NewsSource currentSource = NewsSource.GOLEM;
    private String currentArticle;
    private boolean currentForceWebview;
    private TabLayout sourceTabs;
    private TabLayout.OnTabSelectedListener tabListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        sourceTabs = findViewById(R.id.sourceTabs);
        tabListener = new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Object tag = tab.getTag();
                if (tag != null) {
                    showSource(NewsSource.fromId(tag.toString()));
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        };

        List<NewsSource> enabledSources = SourcePreferences.getEnabledSources(this);
        NewsSource initialSource = resolveInitialSource(enabledSources, savedInstanceState);
        rebuildSourceTabs(enabledSources, initialSource);

        if (savedInstanceState != null) {
            currentArticle = savedInstanceState.getString(CURRENT_ARTICLE);
            currentForceWebview = savedInstanceState.getBoolean(CURRENT_FORCE_WEBVIEW, false);
            if (currentArticle != null && getResources().getBoolean(R.bool.twoPaneMode)) {
                onArticleSelected(currentArticle, currentForceWebview);
            }
        }
    }

    private NewsSource resolveInitialSource(List<NewsSource> enabledSources, Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            Object savedId = savedInstanceState.get(CURRENT_TAB);
            if (savedId instanceof String) {
                for (NewsSource source : enabledSources) {
                    if (source.getId().equals(savedId)) {
                        return source;
                    }
                }
            }
        }
        return enabledSources.get(0);
    }

    private void rebuildSourceTabs(List<NewsSource> sources, NewsSource selectedSource) {
        sourceTabs.clearOnTabSelectedListeners();
        sourceTabs.removeAllTabs();
        int selectedIndex = 0;
        for (int i = 0; i < sources.size(); i++) {
            NewsSource source = sources.get(i);
            sourceTabs.addTab(sourceTabs.newTab().setText(source.getTitle()).setTag(source.getId()));
            if (source.getId().equals(selectedSource.getId())) {
                selectedIndex = i;
            }
        }
        if (sourceTabs.getTabCount() > 0) {
            sourceTabs.getTabAt(selectedIndex).select();
        }
        sourceTabs.addOnTabSelectedListener(tabListener);
        showSource(selectedSource);
    }

    private boolean tabsMatch(List<NewsSource> sources) {
        if (sourceTabs.getTabCount() != sources.size()) {
            return false;
        }
        for (int i = 0; i < sources.size(); i++) {
            TabLayout.Tab tab = sourceTabs.getTabAt(i);
            Object tag = tab == null ? null : tab.getTag();
            if (!sources.get(i).getId().equals(tag)) {
                return false;
            }
        }
        return true;
    }

    private void reloadEnabledSources() {
        List<NewsSource> enabledSources = SourcePreferences.getEnabledSources(this);
        if (tabsMatch(enabledSources)) {
            return;
        }
        NewsSource selected = currentSource;
        boolean stillEnabled = false;
        for (NewsSource source : enabledSources) {
            if (source.getId().equals(currentSource.getId())) {
                stillEnabled = true;
                break;
            }
        }
        if (!stillEnabled) {
            selected = enabledSources.get(0);
        }
        rebuildSourceTabs(enabledSources, selected);
    }

    private void showSource(NewsSource source) {
        ArticleListFragment existing = (ArticleListFragment) getSupportFragmentManager()
                .findFragmentById(R.id.fragment_articlelist);
        if (existing != null && source.getId().equals(existing.getSourceId())) {
            currentSource = source;
            return;
        }

        currentSource = source;
        currentArticle = null;
        currentForceWebview = false;
        if (getResources().getBoolean(R.bool.twoPaneMode)) {
            Fragment detail = getSupportFragmentManager().findFragmentById(R.id.fragment_article);
            if (detail != null && !(detail instanceof WelcomeFragment)) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_article, new WelcomeFragment())
                        .commit();
            }
        }

        ArticleListFragment fragment = ArticleListFragment.newInstance(source.getId());
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_articlelist, fragment)
                .commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NotNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CURRENT_ARTICLE, currentArticle);
        outState.putBoolean(CURRENT_FORCE_WEBVIEW, currentForceWebview);
        outState.putString(CURRENT_TAB, currentSource.getId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadEnabledSources();
        if (!getResources().getBoolean(R.bool.twoPaneMode)) {
            Fragment articleFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_article);
            if (articleFragment instanceof ArticleFragment) {
                getSupportFragmentManager().beginTransaction().remove(articleFragment).commit();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            ArticleListFragment listFragment = (ArticleListFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragment_articlelist);
            if (listFragment != null) {
                listFragment.refresh(true);
            }
            return true;
        } else if (id == R.id.action_share) {
            Uri storeUri = Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName());
            Intent shareIntent = new Intent();
            shareIntent.setAction(Intent.ACTION_SEND);
            shareIntent.putExtra(Intent.EXTRA_TEXT, String.format(getString(R.string.shareAppText), storeUri));
            shareIntent.setType("text/plain");
            startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_share_app)));
            Log.d(TAG, "onOptionsItemSelected: Share App");
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.action_imprint) {
            Intent intent = new Intent(this, ArticleView.class);
            intent.setData(Uri.parse("https://www.golem.de/sonstiges/impressum.html"));
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onArticleSelected(String articleUrl, boolean forceWebview) {
        currentArticle = articleUrl;
        currentForceWebview = forceWebview;
        if (getResources().getBoolean(R.bool.twoPaneMode)) {
            Fragment detail = getSupportFragmentManager().findFragmentById(R.id.fragment_article);
            if (detail instanceof ArticleFragment) {
                ((ArticleFragment) detail).updateArticle(articleUrl, forceWebview);
            } else {
                ArticleFragment articleFragment = ArticleFragment.newInstance(articleUrl, forceWebview);
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_article, articleFragment)
                        .commit();
            }
        } else {
            Intent articleIntent = new Intent(this, ArticleView.class);
            articleIntent.setData(Uri.parse(articleUrl));
            articleIntent.putExtra(ArticleFragment.FORCE_WEBVIEW, forceWebview);
            startActivity(articleIntent);
        }
    }

    @Override
    public void onBackPressed() {
        if (getResources().getBoolean(R.bool.twoPaneMode)) {
            Fragment detail = getSupportFragmentManager().findFragmentById(R.id.fragment_article);
            if (detail instanceof ArticleFragment && ((ArticleFragment) detail).handleBackPressed()) {
                return;
            }
        }
        super.onBackPressed();
    }

    @Override
    public void onArticleSelected(String articleUrl) {
        onArticleSelected(articleUrl, false);
    }
}
