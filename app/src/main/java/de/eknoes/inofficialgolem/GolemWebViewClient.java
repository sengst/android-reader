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

    private static final String HEISE_ARTICLE_SCRIPT = """
            (function() {
                function absoluteUrl(value) {
                    var resolver = document.createElement('a');
                    resolver.href = value;
                    return resolver.href;
                }

                function hide(element) {
                    if (!element) { return; }
                    element.style.setProperty('display', 'none', 'important');
                    element.setAttribute('aria-hidden', 'true');
                    element.tabIndex = -1;
                    var controls = element.querySelectorAll('a, button');
                    for (var i = 0; i < controls.length; i++) {
                        controls[i].tabIndex = -1;
                    }
                }

                function isVideoUrl(value) {
                    var resolver = document.createElement('a');
                    resolver.href = value;
                    var host = resolver.hostname.toLowerCase();
                    var path = resolver.pathname.toLowerCase();
                    return host === 'peertube.heise.de' ||
                            ((host === 'heise.de' || host === 'www.heise.de') &&
                            (path.indexOf('/video') === 0 || path.indexOf('/mediathek') === 0 ||
                            path.indexOf('/video/') !== -1));
                }

                function teaserContainer(anchor) {
                    var element = anchor;
                    while (element && element !== document.body) {
                        var tag = element.tagName ? element.tagName.toLowerCase() : '';
                        var component = element.getAttribute ? element.getAttribute('data-component') : null;
                        var classes = ' ' + String(element.className || '') + ' ';
                        if (tag === 'li' || tag === 'figure' ||
                                component === 'TeaserContainer' ||
                                classes.indexOf(' a-article-teaser ') !== -1 ||
                                classes.indexOf(' teaser ') !== -1) {
                            return element;
                        }
                        element = element.parentElement;
                    }
                    return anchor;
                }

                var holders = document.querySelectorAll('a-img');
                for (var i = 0; i < holders.length; i++) {
                    var source = holders[i].getAttribute('src');
                    var image = holders[i].querySelector('img');
                    if (!source || !image || source.indexOf('${') !== -1) { continue; }
                    image.src = absoluteUrl(source);
                    image.removeAttribute('srcset');
                    image.removeAttribute('loading');
                    image.style.setProperty('width', '100%', 'important');
                    image.style.setProperty('height', 'auto', 'important');
                    image.style.setProperty('object-fit', 'cover', 'important');
                }

                var lazyElements = document.querySelectorAll('img[data-src], img[data-srcset], source[data-srcset]');
                for (var j = 0; j < lazyElements.length; j++) {
                    var lazySource = lazyElements[j].getAttribute('data-src');
                    var lazySrcset = lazyElements[j].getAttribute('data-srcset');
                    if (lazySource) { lazyElements[j].setAttribute('src', absoluteUrl(lazySource)); }
                    if (lazySrcset) { lazyElements[j].setAttribute('srcset', lazySrcset); }
                    lazyElements[j].removeAttribute('loading');
                }

                var lazyImages = document.querySelectorAll('img[loading="lazy"]');
                for (var k = 0; k < lazyImages.length; k++) {
                    lazyImages[k].removeAttribute('loading');
                }

                var players = document.querySelectorAll('a-video, figure.video, .video--fullwidth');
                for (var l = 0; l < players.length; l++) { hide(players[l]); }

                var teasers = document.querySelectorAll('[data-teaser-name]');
                for (var m = 0; m < teasers.length; m++) {
                    var name = teasers[m].getAttribute('data-teaser-name') || '';
                    if (name.toLowerCase().indexOf('video') !== -1) { hide(teasers[m]); }
                }

                var links = document.querySelectorAll('a[href]');
                for (var n = 0; n < links.length; n++) {
                    if (isVideoUrl(links[n].getAttribute('href'))) {
                        hide(teaserContainer(links[n]));
                    }
                }
            })();
            """;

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
        applyHeiseArticleEnhancements(view, url);
    }

    private static void applyHeiseArticleEnhancements(WebView view, String url) {
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        if (!"www.heise.de".equals(host) && !"heise.de".equals(host)) {
            return;
        }

        String path = uri.getPath();
        if (path == null) {
            return;
        }
        boolean isArticle = path.contains(".html") || path.startsWith("/news/")
                || path.startsWith("/bestenlisten/") || path.startsWith("/ratgeber/");
        if (isArticle) {
            view.evaluateJavascript(HEISE_ARTICLE_SCRIPT, null);
        }
    }
}
