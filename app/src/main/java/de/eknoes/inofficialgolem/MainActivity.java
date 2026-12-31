package de.eknoes.inofficialgolem;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements
        ArticleListFragment.OnArticleSelectedListener,
        SharedPreferences.OnSharedPreferenceChangeListener {
    private static final String CURRENT_ARTICLE = "currentArticle";
    private static final String CURRENT_FORCE_WEBVIEW = "currentForceWebview";
    private static final String CURRENT_TAB = "currentTabId";
    private NewsSource currentSource = NewsSource.GOLEM;
    private String currentArticle;
    private boolean currentForceWebview;
    private AppBarLayout sourceAppBar;
    private MaterialToolbar toolbar;
    private TabLayout sourceTabs;
    private TabLayout.OnTabSelectedListener tabListener;
    private final Map<Integer, Drawable> originalMenuIcons = new HashMap<>();
    private Drawable originalOverflowIcon;
    private float legacyAppBarElevation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sourceAppBar = findViewById(R.id.sourceAppBar);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            legacyAppBarElevation = sourceAppBar.getElevation();
        }
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        sourceTabs = findViewById(R.id.sourceTabs);
        applySourceBarStyle();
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
        PreferenceManager.getDefaultSharedPreferences(this)
                .registerOnSharedPreferenceChangeListener(this);
    }

    public void applySourceBarStyle() {
        boolean material3 = SourcePreferences.SOURCE_BAR_M3.equals(
                SourcePreferences.getSourceBarStyle(this));
        int backgroundColor = ContextCompat.getColor(this,
                material3 ? R.color.source_bar_m3_background : R.color.appBarBackground);
        int titleColor = ContextCompat.getColor(this,
                material3 ? R.color.colorOnSurface : R.color.appBarContent);
        int tabColor = ContextCompat.getColor(this,
                material3 ? R.color.colorOnSurfaceVariant : R.color.tabText);
        int selectedTabColor = ContextCompat.getColor(this,
                material3 ? R.color.colorPrimary : R.color.tabSelectedText);
        int indicatorColor = ContextCompat.getColor(this,
                material3 ? R.color.colorPrimary : R.color.colorAccent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            float material3Elevation = 3 * getResources().getDisplayMetrics().density;
            sourceAppBar.setElevation(material3
                    ? Math.max(legacyAppBarElevation, material3Elevation)
                    : legacyAppBarElevation);
        }
        sourceAppBar.setBackgroundColor(backgroundColor);
        toolbar.setBackgroundColor(backgroundColor);
        toolbar.setTitleTextColor(titleColor);
        sourceTabs.setBackgroundColor(backgroundColor);
        sourceTabs.setTabTextColors(tabColor, selectedTabColor);
        sourceTabs.setSelectedTabIndicatorColor(indicatorColor);
        sourceTabs.setTabRippleColor(ColorStateList.valueOf(
                material3 ? indicatorColor : titleColor));
        tintToolbarMenuIcons(material3 ? titleColor : Color.WHITE);
        tintToolbarOverflowIcon(titleColor);
    }

    private void tintToolbarMenuIcons(int color) {
        Menu menu = toolbar.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            Drawable icon = item.getIcon();
            if (icon != null) {
                Drawable original = originalMenuIcons.get(item.getItemId());
                if (original == null) {
                    original = icon;
                    originalMenuIcons.put(item.getItemId(), original);
                }
                Drawable wrapped = DrawableCompat.wrap(original.mutate());
                DrawableCompat.setTint(wrapped, color);
                item.setIcon(wrapped);
            }
        }
    }

    private void tintToolbarOverflowIcon(int color) {
        Drawable overflow = toolbar.getOverflowIcon();
        if (overflow == null) {
            return;
        }
        if (originalOverflowIcon == null) {
            originalOverflowIcon = overflow;
        }
        Drawable wrapped = DrawableCompat.wrap(originalOverflowIcon.mutate());
        DrawableCompat.setTint(wrapped, color);
        toolbar.setOverflowIcon(wrapped);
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
        applySourceBarStyle();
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
    protected void onDestroy() {
        PreferenceManager.getDefaultSharedPreferences(this)
                .unregisterOnSharedPreferenceChangeListener(this);
        super.onDestroy();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        if (SourcePreferences.SOURCE_BAR_STYLE.equals(key)) {
            applySourceBarStyle();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        applySourceBarStyle();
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
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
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
