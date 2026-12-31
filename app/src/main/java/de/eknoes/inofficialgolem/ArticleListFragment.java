package de.eknoes.inofficialgolem;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.DataSetObserver;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.NetworkImageView;
import com.android.volley.toolbox.Volley;
import com.google.android.material.card.MaterialCardView;

import org.jetbrains.annotations.NotNull;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;

import de.eknoes.inofficialgolem.updater.GolemFetcher;
import de.eknoes.inofficialgolem.utils.AdFilter;
import de.eknoes.inofficialgolem.utils.ListPositionUtils;
import de.eknoes.inofficialgolem.utils.NetworkUtils;
import de.eknoes.inofficialgolem.utils.SourceColorUtils;

/**
 * Zeigt die Artikelliste einer News-Quelle an.
 */
public class ArticleListFragment extends Fragment {
    private static final String TAG = "ArticleListFragment";
    private static final String ARG_SOURCE = "source";
    private static final String STATE_FIRST_VISIBLE_POSITION = "firstVisiblePosition";
    private static final String STATE_FIRST_VISIBLE_TOP = "firstVisibleTop";
    private static final String STATE_FIRST_VISIBLE_ARTICLE = "firstVisibleArticle";
    private GolemFetcher fetcher;
    private ArticleAdapter listAdapter;
    private SwipeRefreshLayout mSwipeLayout;
    private ListView listView;
    private View sourceHeader;
    private ImageView sourceLogo;
    private TextView sourceHeaderTitle;
    private ImageButton sourceHomepageButton;
    private int firstVisiblePosition;
    private int firstVisibleTop;
    private String firstVisibleArticleUrl;
    private OnArticleSelectedListener mListener;
    private NewsSource source = NewsSource.GOLEM;

    public ArticleListFragment() {
        super(R.layout.fragment_articlelist);
    }

    public static ArticleListFragment newInstance(String sourceId) {
        ArticleListFragment fragment = new ArticleListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_SOURCE, sourceId);
        fragment.setArguments(args);
        return fragment;
    }

    public String getSourceId() {
        return source.getId();
    }

    @Override
    public void onCreateOptionsMenu(@NotNull Menu menu, @NotNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.menu_articlelist, menu);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).applySourceBarStyle();
        }
    }

    @Override
    public void onAttach(@NotNull Context context) {
        super.onAttach(context);
        try {
            mListener = (OnArticleSelectedListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context + " must implement OnArticleSelectedListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            source = NewsSource.fromId(getArguments().getString(ARG_SOURCE));
        }
        setHasOptionsMenu(true);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mSwipeLayout = view.findViewById(R.id.swipeRefresh);
        listView = view.findViewById(R.id.articleList);
        sourceHeader = view.findViewById(R.id.sourceHeader);
        sourceLogo = view.findViewById(R.id.sourceLogo);
        sourceHeaderTitle = view.findViewById(R.id.sourceHeaderTitle);
        sourceHomepageButton = view.findViewById(R.id.sourceHomepageButton);
        sourceHomepageButton.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_VIEW, Uri.parse(source.getHomepageUrl()))));

        Log.d(TAG, "onStart: Creating Article List Adapter");
        listAdapter = new ArticleAdapter();
        listView.setAdapter(listAdapter);
        if (savedInstanceState != null) {
            firstVisiblePosition = savedInstanceState.getInt(STATE_FIRST_VISIBLE_POSITION, 0);
            firstVisibleTop = savedInstanceState.getInt(STATE_FIRST_VISIBLE_TOP, 0);
            firstVisibleArticleUrl = savedInstanceState.getString(STATE_FIRST_VISIBLE_ARTICLE);
        }
        restoreListPosition();
        // Nur Golem-Artikel koennen in der App als Text dargestellt werden,
        // alle anderen Quellen oeffnen die Website in der WebView
        listView.setOnItemClickListener((parent, view1, position, id) -> mListener.onArticleSelected(listAdapter.getItem(position).getUrl(), source != NewsSource.GOLEM));
        listView.setOnItemLongClickListener((parent, view12, position, id) -> {
            mListener.onArticleSelected(listAdapter.getItem(position).getUrl(), true);
            return true;
        });

        mSwipeLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refresh(true);
            }
        });
        applySourceAppearance(view);
    }

    private void applySourceAppearance(View root) {
        Context context = getContext();
        if (root == null || context == null) {
            return;
        }
        boolean accentEnabled = SourcePreferences.isAccentEnabled(context);
        boolean showLogo = SourcePreferences.showSourceLogos(context);
        int sourceColor = SourcePreferences.getSourceColor(context, source);
        int backgroundColor = accentEnabled ? sourceColor
                : ContextCompat.getColor(context, R.color.colorSurface);
        root.setBackgroundColor(backgroundColor);
        if (mSwipeLayout != null) {
            mSwipeLayout.setBackgroundColor(backgroundColor);
        }
        if (listView != null) {
            listView.setBackgroundColor(backgroundColor);
        }
        if (sourceHeader != null) {
            sourceHeader.setVisibility(showLogo ? View.VISIBLE : View.GONE);
            if (showLogo) {
                int headerColor = accentEnabled ? sourceColor
                        : ContextCompat.getColor(context, R.color.appBarBackground);
                int headerTextColor = SourceColorUtils.readableTextColor(headerColor);
                sourceHeader.setBackgroundColor(headerColor);
                sourceLogo.setImageResource(source.getLogoResId());
                sourceLogo.setContentDescription(getString(R.string.source_logo_desc, source.getTitle()));
                sourceHeaderTitle.setText(source.getTitle());
                sourceHeaderTitle.setTextColor(headerTextColor);
                if (sourceHomepageButton != null) {
                    sourceHomepageButton.setColorFilter(headerTextColor);
                    sourceHomepageButton.setContentDescription(
                            getString(R.string.source_homepage_desc, source.getTitle()));
                }
            }
        }
    }

    private void captureListPosition() {
        if (listView == null) {
            return;
        }

        firstVisiblePosition = listView.getFirstVisiblePosition();
        View firstVisibleChild = listView.getChildAt(0);
        firstVisibleTop = firstVisibleChild == null ? 0 : firstVisibleChild.getTop();
        if (listAdapter != null && firstVisiblePosition >= 0
                && firstVisiblePosition < listAdapter.getCount()) {
            firstVisibleArticleUrl = listAdapter.getItem(firstVisiblePosition).getUrl();
        } else {
            firstVisibleArticleUrl = null;
        }
    }

    private void restoreListPosition() {
        listView.post(() -> {
            if (listView == null || listAdapter == null) {
                return;
            }
            List<String> articleUrls = listAdapter.getArticleUrls();
            if (!articleUrls.isEmpty()) {
                int position = ListPositionUtils.resolveArticlePosition(
                        articleUrls, firstVisibleArticleUrl, firstVisiblePosition);
                listView.setSelectionFromTop(position, firstVisibleTop);
            }
        });
    }

    @Override
    public void onPause() {
        captureListPosition();
        super.onPause();
    }

    @Override
    public void onSaveInstanceState(@NotNull Bundle outState) {
        captureListPosition();
        outState.putInt(STATE_FIRST_VISIBLE_POSITION, firstVisiblePosition);
        outState.putInt(STATE_FIRST_VISIBLE_TOP, firstVisibleTop);
        outState.putString(STATE_FIRST_VISIBLE_ARTICLE, firstVisibleArticleUrl);
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        captureListPosition();
        listView = null;
        sourceHeader = null;
        sourceLogo = null;
        sourceHeaderTitle = null;
        sourceHomepageButton = null;
        super.onDestroyView();
    }

    @Override
    public void onResume() {
        super.onResume();
        applySourceAppearance(getView());
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
        long lastRefresh = PreferenceManager.getDefaultSharedPreferences(getContext())
                .getLong(SourcePreferences.refreshKey(source), 0);
        int refreshLimit = PreferenceManager.getDefaultSharedPreferences(getContext()).getInt("refresh_limit", 5);
        boolean emptyList = listAdapter == null || listAdapter.getCount() == 0;
        boolean expired = refreshLimit != 0
                && lastRefresh + ((long) refreshLimit * 1000 * 60) < new Date().getTime();

        if (emptyList || expired) {
            Log.d(TAG, "onResume: Refresh source " + source.getId());
            refresh(false);
        }
    }

    void refresh(boolean force) {
        if (!force && PreferenceManager.getDefaultSharedPreferences(getContext()).getBoolean("only_wifi", false)) {
            if (!NetworkUtils.hasWifiConnection(getContext())) {
                return;
            }
        }
        if (fetcher == null || fetcher.getStatus() != AsyncTask.Status.RUNNING) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled()) {
                mSwipeLayout.setRefreshing(true);
            }

            fetcher = new GolemFetcher(requireContext(), source, () -> {
                if (listAdapter != null) {
                    listAdapter.notifyDataSetChanged();
                }
                mSwipeLayout.setRefreshing(false);
                return null;
            });
            fetcher.execute();
        }
    }


    public interface OnArticleSelectedListener {
        void onArticleSelected(String articleUrl, boolean forceWebview);

        void onArticleSelected(String articleUrl);
    }

    private class ArticleAdapter extends BaseAdapter {

        private final SQLiteDatabase db;
        private final ImageLoader imgLoader;
        private final Context context;
        private final List<Article> articles = new ArrayList<>();

        ArticleAdapter() {
            super();
            context = requireContext().getApplicationContext();
            FeedReaderDbHelper dbHelper = FeedReaderDbHelper.getInstance(context);
            db = dbHelper.getReadableDatabase();
            loadData();
            this.registerDataSetObserver(new DataSetObserver() {
                @Override
                public void onChanged() {
                    super.onChanged();
                    loadData();
                }
            });

            imgLoader = new ImageLoader(Volley.newRequestQueue(context), new ImageLoader.ImageCache() {
                private final LruCache<String, Bitmap> mCache = new LruCache<>(10);

                @Override
                public Bitmap getBitmap(String url) {
                    return mCache.get(url);
                }

                @Override
                public void putBitmap(String url, Bitmap bitmap) {
                    mCache.put(url, bitmap);
                }
            });
        }

        private void loadData() {
            String[] columns = {
                    FeedReaderContract.Article.COLUMN_NAME_ID,
                    FeedReaderContract.Article.COLUMN_NAME_TITLE,
                    FeedReaderContract.Article.COLUMN_NAME_SUBHEADING,
                    FeedReaderContract.Article.COLUMN_NAME_TEASER,
                    FeedReaderContract.Article.COLUMN_NAME_DATE,
                    FeedReaderContract.Article.COLUMN_NAME_IMG,
                    FeedReaderContract.Article.COLUMN_NAME_URL,
                    FeedReaderContract.Article.COLUMN_NAME_COMMENTURL,
                    FeedReaderContract.Article.COLUMN_NAME_COMMENTNR,
                    FeedReaderContract.Article.COLUMN_NAME_OFFLINE,
                    FeedReaderContract.Article.COLUMN_NAME_FULLTEXT
            };

            String sort = FeedReaderContract.Article.COLUMN_NAME_DATE + " DESC";
            String limit = "0, " + PreferenceManager.getDefaultSharedPreferences(context).getInt("article_limit", 200);

            boolean hideAds = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("hide_ads", true);
            boolean showHeisePlus = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("show_heise_plus", false);
            boolean showT3nPlus = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("show_t3n_plus", false);
            boolean showGolemPlus = PreferenceManager.getDefaultSharedPreferences(context).getBoolean("show_golem_plus", false);

            // Nur Artikel der eigenen News-Quelle laden
            String selection = FeedReaderContract.Article.COLUMN_NAME_SOURCE + " = ?";
            String[] selectionArgs = {source.getId()};

            Cursor cursor = db.query(
                    FeedReaderContract.Article.TABLE_NAME,
                    columns,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sort,
                    limit);
            articles.clear();
            try {
                while (cursor.moveToNext()) {
                    Article a = new Article();
                    a.setId(cursor.getInt(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_ID)));
                    a.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_TITLE)));
                    a.setSubheadline(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_SUBHEADING)));
                    a.setTeaser(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_TEASER)));
                    a.setDate(cursor.getLong(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_DATE)));
                    a.setImgUrl(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_IMG)));
                    a.setCommentUrl(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_COMMENTURL)));
                    a.setCommentNr(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_COMMENTNR)));
                    a.setUrl(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_URL)));
                    a.setOffline(cursor.getInt(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_OFFLINE)) == 1);
                    a.setFulltext(cursor.getString(cursor.getColumnIndexOrThrow(FeedReaderContract.Article.COLUMN_NAME_FULLTEXT)));

                    if (AdFilter.isGolemKarrierewelt(source, a.getTitle(), a.getSubheadline(),
                            a.getTeaser(), a.getUrl())) {
                        continue;
                    }

                    // Werbung und Bezahlartikel nach den Regeln der eigenen Quelle ausblenden
                    if (hideAds && AdFilter.isAd(source, a.getTitle(), a.getSubheadline(), a.getTeaser(),
                            showHeisePlus, showT3nPlus, showGolemPlus, a.getUrl())) {
                        continue;
                    }
                    articles.add(a);
                }
            } finally {
                cursor.close();
            }
        }

        @Override
        public int getCount() {
            return articles.size();
        }

        @Override
        public Article getItem(int position) {
            return articles.get(position);
        }

        List<String> getArticleUrls() {
            List<String> urls = new ArrayList<>(articles.size());
            for (Article article : articles) {
                urls.add(article.getUrl());
            }
            return urls;
        }

        @Override
        public long getItemId(int position) {
            return articles.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            String design = PreferenceManager.getDefaultSharedPreferences(context)
                    .getString("article_design", "m3_cards");
            ViewHolder holder = view == null ? null : (ViewHolder) view.getTag();
            if (holder == null || !design.equals(holder.design)) {
                int layout = "classic".equals(design)
                        ? R.layout.list_article_classic : R.layout.list_article;
                view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
                holder = new ViewHolder(view, design);
                view.setTag(holder);
            }

            Article art = getItem(position);
            String infoText = String.format(context.getResources().getString(R.string.article_published),
                    DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT).format(art.getDate()));

            holder.title.setText(art.getTitle());
            holder.info.setText(infoText);
            bindOptionalText(holder.subheading, art.getSubheadline());
            bindOptionalText(holder.teaser, art.getTeaser());
            bindTextColors(holder, design);
            applyCardStyle(holder);

            boolean hasImage = art.getImgUrl() != null && !art.getImgUrl().trim().isEmpty();
            holder.image.setVisibility(hasImage ? View.VISIBLE : View.GONE);
            holder.image.setImageUrl(hasImage ? art.getImgUrl() : null, imgLoader);
            return view;
        }

        private void bindOptionalText(TextView view, String value) {
            boolean present = value != null && !value.trim().isEmpty();
            view.setVisibility(present ? View.VISIBLE : View.GONE);
            view.setText(present ? value : null);
        }

        private void bindTextColors(ViewHolder holder, String design) {
            int titleColor = ContextCompat.getColor(context, R.color.colorOnSurface);
            int captionColor = ContextCompat.getColor(context, R.color.colorOnSurfaceVariant);
            if ("classic".equals(design)) {
                if (SourcePreferences.isAccentEnabled(context)) {
                    int textColor = SourceColorUtils.readableTextColor(
                            SourcePreferences.getSourceColor(context, source));
                    titleColor = textColor;
                    captionColor = textColor;
                }
            } else if (SourcePreferences.hasCustomCardTextColor(context)) {
                titleColor = SourcePreferences.getCardTextColor(context);
                captionColor = titleColor;
            }
            holder.title.setTextColor(titleColor);
            holder.teaser.setTextColor(titleColor);
            holder.subheading.setTextColor(captionColor);
            holder.info.setTextColor(captionColor);
        }

        private void applyCardStyle(ViewHolder holder) {
            if (holder.card == null) {
                return;
            }
            String style = SourcePreferences.getCardStyle(context);
            boolean elevated = SourcePreferences.CARD_ELEVATED.equals(style);
            boolean filled = SourcePreferences.CARD_FILLED.equals(style);
            boolean outlined = !elevated && !filled;
            float density = context.getResources().getDisplayMetrics().density;

            holder.card.setCardBackgroundColor(
                    SourcePreferences.getCardBackgroundColor(context));
            holder.card.setCardElevation(elevated ? 2 * density : 0);
            holder.card.setStrokeWidth(outlined ? Math.max(1, Math.round(density)) : 0);
            holder.card.setStrokeColor(ContextCompat.getColor(context, R.color.colorOutline));
            holder.card.setUseCompatPadding(elevated);
        }

        private class ViewHolder {
            final String design;
            final TextView teaser;
            final TextView title;
            final TextView subheading;
            final TextView info;
            final NetworkImageView image;
            final MaterialCardView card;

            ViewHolder(View view, String design) {
                this.design = design;
                card = view.findViewById(R.id.articleCard);
                teaser = view.findViewById(R.id.articleTeaser);
                title = view.findViewById(R.id.articleTitle);
                subheading = view.findViewById(R.id.articleSubtitle);
                info = view.findViewById(R.id.articleInfo);
                image = view.findViewById(R.id.articleImage);
            }
        }
    }


}
