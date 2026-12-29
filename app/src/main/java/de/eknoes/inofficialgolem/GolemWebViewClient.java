successfully downloaded text file (SHA: f718145ffd67b6d60c7bbe34ae7d2326fd99603b)
successfully downloaded text file (SHA: d9836b1e9e47c1c6719e5860a93aca4ad862562e)
package de.eknoes.inofficialgolem;

import android.annotation.TargetApi;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Created by soenke on 12.04.16.
 */
class GolemWebViewClient extends WebViewClient {

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        String host = Uri.parse(url).getHost();
        if (host == null || isNewsHost(host)) {
            return false;
        }
        // Otherwise, the link is not for a page on my site, so launch another Activity that handles URLs
        if(!url.startsWith("http")) {
            url = "http://" + url;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        PackageManager packageManager = view.getContext().getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
            view.getContext().startActivity(intent);
        }
        return true;
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        if (request.getUrl().getHost() == null || isNewsHost(request.getUrl().getHost())) {
            return false;
        }
        // Otherwise, the link is not for a page on my site, so launch another Activity that handles URLs
        Intent intent = new Intent(Intent.ACTION_VIEW, request.getUrl());
        PackageManager packageManager = view.getContext().getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
			view.getContext().startActivity(intent);
        } else {
        	view.loadUrl(request.getUrl().toString());
		}
        return true;
    }

    /** Hosts deren Seiten in der WebView angezeigt werden (alle unterstuetzten News-Quellen). */
    private static boolean isNewsHost(String host) {
        return host.equals("www.golem.de") || host.equals("golem.de")
                || host.equals("forum.golem.de") || host.equals("account.golem.de")
                || host.equals("www.heise.de") || host.equals("heise.de")
                || host.equals("www.notebookcheck.com") || host.equals("notebookcheck.com")
                || host.equals("www.planetfoss.net") || host.equals("planetfoss.net");
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
        if (android.os.Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT_WATCH) {
            // disable scroll on touch
            view.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return (event.getAction() == MotionEvent.ACTION_MOVE);
                }
            });
        }
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        if (android.os.Build.VERSION.SDK_INT <= Build.VERSION_CODES.KITKAT_WATCH) {
            // disable scroll on touch
            view.setOnTouchListener(null);
        }
    }


}
