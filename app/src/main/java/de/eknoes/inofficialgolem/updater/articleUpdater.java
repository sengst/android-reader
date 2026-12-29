successfully downloaded text file (SHA: 772be26040db6c8b85be3d9b3baababbbb17d62d)
package de.eknoes.inofficialgolem.updater;

import android.content.Context;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.util.Log;
import com.android.volley.*;
import com.android.volley.toolbox.RequestFuture;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import de.eknoes.inofficialgolem.NewsSource;

/**
 * Fetches articles for a news source (Golem optional mit Pur-Abo, heise, Notebookcheck, PlanetFOSS).
 */
public class articleUpdater extends GolemUpdater {

    private final RequestQueue queue;
    private final NewsSource source;
    private boolean useAbo;
    private String aboKey;
    final boolean insertNew;

    /** Golem-Feed, optional mit Pur-Abo. */
    public articleUpdater(Context c, boolean useAbo, boolean insertNew) {
        super(c);
        this.source = NewsSource.GOLEM;
        this.insertNew = insertNew;
        queue = Volley.newRequestQueue(context);
        this.useAbo = useAbo;
        if (useAbo)
            aboKey = PreferenceManager.getDefaultSharedPreferences(context).getString("abo_key", null);

        if (aboKey == null)
            this.useAbo = false;
    }

    /** Andere News-Quellen (heise, Notebookcheck, PlanetFOSS). */
    public articleUpdater(Context c, NewsSource source, boolean insertNew) {
        super(c);
        this.source = source;
        this.insertNew = insertNew;
        queue = Volley.newRequestQueue(context);
        this.useAbo = false;
    }

    @Override
    public List<GolemItem> getItems() throws TimeoutError, NoConnectionError, AuthFailureError {
        Log.d(TAG, "getItems: Fetching feed for " + source.getId());
        RequestFuture<String> future = RequestFuture.newFuture();
        StringRequest request = new StringRequest(buildFeedURL(), future, future);
        queue.add(request);
        try {
            String response = future.get(15, TimeUnit.SECONDS);
            return getItems(response, createParser());

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            if (e.getCause() instanceof NoConnectionError || e.getCause() instanceof TimeoutError) {
                Log.d(TAG, "getItems: No Connection");
                throw new NoConnectionError();
            } else if (e.getCause() instanceof AuthFailureError) {
                Log.d(TAG, "getItems: Invalid Abo key");
                throw new AuthFailureError();
            }
        } catch (TimeoutException e) {
            e.printStackTrace();
            throw new TimeoutError();
        }

        return new LinkedList<>();
    }

    private GolemRSSParser createParser() {
        switch (source) {
            case HEISE:
                return new HeiseParser();
            case NOTEBOOKCHECK:
                return new NotebookcheckParser();
            case PLANETFOSS:
                return new PlanetfossParser();
            case GOLEM:
            default:
                return useAbo ? new GolemAboParser() : new GolemRSSParser();
        }
    }

    static List<GolemItem> getItems(String feed, GolemRSSParser parser) {
        return parser.parse(feed);
    }

    private String buildFeedURL() {
        if (source != NewsSource.GOLEM) {
            return source.getFeedUrl();
        }
        if (!this.useAbo) {
            Log.d(TAG, "buildFeedURL: Use public RSS feed");
            return NewsSource.GOLEM.getFeedUrl();
        }

        Log.d(TAG, "buildFeedURL: Using private feed");
        return "https://rss.golem.de/rss_sub_media.php?token=" + Uri.encode(this.aboKey);
    }

}
