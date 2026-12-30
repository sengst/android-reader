package de.eknoes.inofficialgolem.updater;

import android.content.Context;
import android.net.Uri;
import android.preference.PreferenceManager;
import android.util.Log;
import com.android.volley.*;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.RequestFuture;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.ArrayList;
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

    private static final int PLANETFOSS_IMAGE_LIMIT = 10;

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
        StringRequest request = createStringRequest(buildFeedURL(), future);
        queue.add(request);
        try {
            String response = future.get(15, TimeUnit.SECONDS);
            List<GolemItem> items = getItems(response, createParser());
            if (source == NewsSource.PLANETFOSS) {
                enrichPlanetfossImages(items);
            }
            return items;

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

    private StringRequest createStringRequest(String url, RequestFuture<String> future) {
        return new StringRequest(url, future, future) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                String decoded = FeedDecoder.decode(response.data, response.headers.get("Content-Type"));
                return Response.success(decoded, HttpHeaderParser.parseCacheHeaders(response));
            }
        };
    }

    /** Ergänzt fehlende Planetfoss-Bilder aus den Metadaten der verlinkten Artikelseiten. */
    private void enrichPlanetfossImages(List<GolemItem> items) {
        List<GolemItem> targets = new ArrayList<>();
        List<RequestFuture<String>> futures = new ArrayList<>();

        for (GolemItem item : items) {
            if (targets.size() >= PLANETFOSS_IMAGE_LIMIT) {
                break;
            }
            if (item.getUrl() == null || item.hasProp(GolemItem.ItemProperties.IMG_URL)) {
                continue;
            }

            RequestFuture<String> imageFuture = RequestFuture.newFuture();
            queue.add(createStringRequest(item.getUrl(), imageFuture));
            targets.add(item);
            futures.add(imageFuture);
        }

        for (int i = 0; i < targets.size(); i++) {
            try {
                String html = futures.get(i).get(8, TimeUnit.SECONDS);
                String imageUrl = FeedHtml.extractOgImage(html, targets.get(i).getUrl());
                if (imageUrl != null) {
                    targets.get(i).setProp(GolemItem.ItemProperties.IMG_URL, imageUrl);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException e) {
                Log.d(TAG, "Planetfoss-Bild konnte nicht geladen werden: " + targets.get(i).getUrl());
            }
        }
    }

    private GolemRSSParser createParser() {
        switch (source) {
            case HEISE:
                return new HeiseParser();
            case NOTEBOOKCHECK:
                return new NotebookcheckParser();
            case PLANETFOSS:
                return new PlanetfossParser();
            case FUTUREZONE:
            case COMPUTERBASE:
            case T3N:
            case WINFUTURE:
            case NETZWELT:
            case BASICTHINKING:
                return new GenericFeedParser(source);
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
