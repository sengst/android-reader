package de.eknoes.inofficialgolem.updater;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.preference.PreferenceManager;
import android.util.Log;
import android.widget.Toast;
import com.android.volley.AuthFailureError;
import com.android.volley.NoConnectionError;
import com.android.volley.TimeoutError;
import de.eknoes.inofficialgolem.FeedReaderContract;
import de.eknoes.inofficialgolem.NewsSource;
import de.eknoes.inofficialgolem.FeedReaderDbHelper;
import de.eknoes.inofficialgolem.R;
import de.eknoes.inofficialgolem.utils.AdFilter;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Created by soenke on 27.08.16.
 */
public class GolemFetcher extends AsyncTask<Void, Float, GolemFetcher.FETCH_STATE> {
    private static final String TAG = "GolemFetcher";
    private SQLiteDatabase db;
    private final articleUpdater[] updater;
    private final NewsSource source;
    private final WeakReference<Context> context;
    private final Callable<Void> notifier;

    public GolemFetcher(Context context, NewsSource source, Callable<Void> notifier) {
        this.source = source;
        try {
            this.db = FeedReaderDbHelper.getInstance(context.getApplicationContext()).getWritableDatabase();
        } catch (SQLException exception) {
            Log.e(TAG, "GolemFetcher: Could not open Database: ", exception);
            Toast.makeText(context, R.string.error_database, Toast.LENGTH_LONG).show();
            this.cancel(true);
        }
        this.context = new WeakReference<>(context);
        this.notifier = notifier;

        List<articleUpdater> updaters = new ArrayList<>();
        if (source == NewsSource.GOLEM) {
            if (PreferenceManager.getDefaultSharedPreferences(context).getBoolean("has_abo", false)) {
                updaters.add(new articleUpdater(context, true, true));
                updaters.add(new articleUpdater(context, false, false));
            } else {
                updaters.add(new articleUpdater(context, false, true));
            }
        } else {
            updaters.add(new articleUpdater(context, source, true));
        }
        updater = updaters.toArray(new articleUpdater[0]);
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        Context ctx = context.get();
        if(ctx != null) {
            ConnectivityManager connMgr = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = null;
            if (connMgr != null) {
                networkInfo = connMgr.getActiveNetworkInfo();
            }
        }
    }

    @Override
    protected GolemFetcher.FETCH_STATE doInBackground(Void... voids) {
        Context ctx = context.get();
        if(ctx != null) {
            ConnectivityManager connMgr = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo networkInfo = null;
            if (connMgr != null) {
                networkInfo = connMgr.getActiveNetworkInfo();
            }
            if (networkInfo != null && networkInfo.isConnected()) {
                FETCH_STATE result = FETCH_STATE.SUCCESS;
                for (int i = 0; i < updater.length; i++) {
                    articleUpdater u = updater[i];
                    try {
                        List<GolemItem> items = u.getItems();
                        if (items != null && items.size() != 0) {
                            writeArticles(items, u.insertNew);
                        } else {
                            Log.d(TAG, "doInBackground: Updater did not return items");
                        }
                    } catch (TimeoutError e) {
                        result = FETCH_STATE.TIMEOUT;
                    } catch (NoConnectionError e) {
                        result = FETCH_STATE.NO_CONNECTION;
                    } catch (AuthFailureError authFailureError) {
                        result = FETCH_STATE.ABO_INVALID;
                    } catch (RuntimeException parseError) {
                        Log.e(TAG, "doInBackground: Feed konnte nicht verarbeitet werden: " + source.getId(), parseError);
                        result = FETCH_STATE.UNDEFINED_ERROR;
                    }
                }

                if (result == FETCH_STATE.SUCCESS) {
                    long now = new Date().getTime();
                    PreferenceManager.getDefaultSharedPreferences(ctx).edit()
                            .putLong("last_refresh", now)
                            .putLong(de.eknoes.inofficialgolem.SourcePreferences.refreshKey(source), now)
                            .apply();
                }
                return result;
            }
            return FETCH_STATE.NO_CONNECTION;
        }
        return FETCH_STATE.UNDEFINED_ERROR;
    }

    @Override
    protected void onPostExecute(GolemFetcher.FETCH_STATE finished) {
        super.onPostExecute(finished);

        int msgString;
        switch (finished) {
            case SUCCESS:
                msgString = R.string.refresh_success;
                break;
            case NO_CONNECTION:
                msgString = R.string.refresh_error_connection;
                break;
            case TIMEOUT:
                msgString = R.string.refresh_error_timeout;
                break;
            case ABO_INVALID:
                msgString = R.string.refresh_error_invalid_abo;
                break;
            case UNDEFINED_ERROR:
            default:
                msgString = R.string.refresh_error_undefined;
        }
        Context ctx = context.get();
        if(ctx != null) {
            Toast.makeText(ctx, msgString, Toast.LENGTH_SHORT).show();
            if (finished == FETCH_STATE.ABO_INVALID) {
                PreferenceManager.getDefaultSharedPreferences(ctx).edit().putBoolean("has_abo", false).apply();
                Toast.makeText(ctx, R.string.golem_token_reset, Toast.LENGTH_SHORT).show();
            }
        }
        try {
            notifier.call();
        } catch (Exception e) {
            Log.w(TAG, "onPostExecute: " + e.getMessage());
        }
    }

    private void writeArticles(List<GolemItem> articles, boolean insertNew) {
        Context ctx = context.get();
        boolean hideAds = ctx == null
                || PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("hide_ads", true);
        boolean showHeisePlus = ctx != null
                && PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("show_heise_plus", false);
        boolean showT3nPlus = ctx != null
                && PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("show_t3n_plus", false);
        boolean showGolemPlus = ctx != null
                && PreferenceManager.getDefaultSharedPreferences(ctx).getBoolean("show_golem_plus", false);
        for (GolemItem item : articles) {
            if (isCancelled() || db == null) {
                return;
            }

            if (item.getUrl() == null) {
                continue;
            }

            NewsSource itemSource = NewsSource.fromId(item.getProp(GolemItem.ItemProperties.SOURCE));

            if (AdFilter.isGolemKarrierewelt(itemSource, item.getProp(GolemItem.ItemProperties.TITLE),
                    item.getProp(GolemItem.ItemProperties.CATEGORIES),
                    item.getProp(GolemItem.ItemProperties.TEASER), item.getUrl())) {
                Log.d(TAG, "writeArticles: Skipping Golem Karrierewelt: "
                        + item.getProp(GolemItem.ItemProperties.TITLE));
                continue;
            }

            // Skip advertisements and paid articles (source specific rules) so they never enter the local database
            if (hideAds && AdFilter.isAd(itemSource, item.getProp(GolemItem.ItemProperties.TITLE),
                    item.getProp(GolemItem.ItemProperties.CATEGORIES),
                    item.getProp(GolemItem.ItemProperties.TEASER), showHeisePlus, showT3nPlus, showGolemPlus, item.getUrl())) {
                Log.d(TAG, "writeArticles: Skipping ad article: " + item.getProp(GolemItem.ItemProperties.TITLE));
                continue;
            }

            int id = item.getId();

            if (item.getUrl().startsWith("http://")) {
                item.setUrl(item.getUrl().replace("http://", "https://"));
            }

            if (item.getUrl().endsWith("-rss.html")) {
                item.setUrl(item.getUrl().substring(0, (item.getUrl().length() - "-rss.html".length())) + ".html");
            }

            String[] cols = {FeedReaderContract.Article.COLUMN_NAME_ID};
            Cursor cursor = db.query(
                    FeedReaderContract.Article.TABLE_NAME,
                    cols,
                    "url='" + item.getUrl() + "'",
                    null,
                    null,
                    null,
                    null);
            if (cursor.getCount() > 0) {
                cursor.moveToFirst();
                id = cursor.getInt(cursor.getColumnIndex(FeedReaderContract.Article.COLUMN_NAME_ID));
            }

            cursor.close();



            ContentValues values = new ContentValues();

            values.put(FeedReaderContract.Article.COLUMN_NAME_URL, item.getUrl());
            values.put(FeedReaderContract.Article.COLUMN_NAME_SOURCE, itemSource.getId());

            if (item.hasProp(GolemItem.ItemProperties.TITLE)) {
                if (itemSource == NewsSource.GOLEM || itemSource == NewsSource.HEISE
                        || itemSource == NewsSource.NOTEBOOKCHECK || itemSource == NewsSource.PLANETFOSS) {
                    String[] titles = item.getProp(GolemItem.ItemProperties.TITLE).split(":");
                    if (titles.length != 2) {
                        values.put(FeedReaderContract.Article.COLUMN_NAME_TITLE, item.getProp(GolemItem.ItemProperties.TITLE));
                    } else {
                        values.put(FeedReaderContract.Article.COLUMN_NAME_TITLE, titles[1].trim());
                        values.put(FeedReaderContract.Article.COLUMN_NAME_SUBHEADING, titles[0].trim());
                    }
                } else {
                    values.put(FeedReaderContract.Article.COLUMN_NAME_TITLE, item.getProp(GolemItem.ItemProperties.TITLE));
                }
            }
            if (item.hasProp(GolemItem.ItemProperties.CATEGORIES)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_SUBHEADING,
                        item.getProp(GolemItem.ItemProperties.CATEGORIES));
            }
            if (item.hasProp(GolemItem.ItemProperties.TEASER)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_TEASER, item.getProp(GolemItem.ItemProperties.TEASER));
            }

            if (item.hasProp(GolemItem.ItemProperties.DATE)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_DATE, item.getProp(GolemItem.ItemProperties.DATE));
            }

            if (item.hasProp(GolemItem.ItemProperties.FULLTEXT)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_FULLTEXT, item.getProp(GolemItem.ItemProperties.FULLTEXT));
                values.put(FeedReaderContract.Article.COLUMN_NAME_OFFLINE, item.getProp(GolemItem.ItemProperties.OFFLINE_AVAILABLE));
            }

            if (item.hasProp(GolemItem.ItemProperties.OFFLINE_AVAILABLE)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_OFFLINE, Boolean.valueOf(item.getProp(GolemItem.ItemProperties.OFFLINE_AVAILABLE)));
            }

            if (item.hasProp(GolemItem.ItemProperties.IMG_URL)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_IMG, item.getProp(GolemItem.ItemProperties.IMG_URL));
            }

            if (item.hasProp(GolemItem.ItemProperties.COMMENT_URL)) {
                values.put(FeedReaderContract.Article.COLUMN_NAME_COMMENTURL, item.getProp(GolemItem.ItemProperties.COMMENT_URL));
            }

            if (id != 0) {
                Log.d(TAG, "doInBackground: Updating article with id " + id + ": Date " + item.getProp(GolemItem.ItemProperties.DATE));
                db.update(FeedReaderContract.Article.TABLE_NAME, values, FeedReaderContract.Article._ID + "='" + id + "'", null);
            } else if (insertNew) {
                Log.d(TAG, "doInBackground: Creating new article with Title " + item.getProp(GolemItem.ItemProperties.TITLE));
                db.insert(FeedReaderContract.Article.TABLE_NAME, null, values);
            }
        }
    }

    enum FETCH_STATE {SUCCESS, NO_CONNECTION, TIMEOUT, ABO_INVALID, UNDEFINED_ERROR}
}
