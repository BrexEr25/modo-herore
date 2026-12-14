package es.modoheroe.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

import java.io.InputStream;

public class MainActivity extends Activity {
    static final String HOST = "appassets.androidplatform.net";
    static final String START = "https://" + HOST + "/www/index.html";
    private WebView web;
    private WebViewAssetLoader loader;
    private boolean loaded = false;
    private String pendingGo = null;
    private GeolocationPermissions.Callback geoCb = null;
    private String geoOrigin = null;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#FF6B4A"));
        Notif.channel(this);
        loader = new WebViewAssetLoader.Builder()
                .setDomain(HOST)
                .addPathHandler("/www/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#FFF3E3"));
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setTextZoom(100);
        s.setGeolocationEnabled(true);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.addJavascriptInterface(new Bridge(), "MHNative");
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
                if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        || checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    cb.invoke(origin, true, false);
                } else {
                    geoCb = cb; geoOrigin = origin;
                    requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 8);
                }
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("fonts.googleapis.com".equals(u.getHost())) {
                    try {
                        InputStream in = getAssets().open("fonts/fonts.css");
                        return new WebResourceResponse("text/css", "utf-8", in);
                    } catch (Exception e) { return null; }
                }
                return loader.shouldInterceptRequest(u);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) {}
                return true;
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                loaded = true;
                if (pendingGo != null) { go(pendingGo); pendingGo = null; }
            }
        });
        String g = getIntent() != null ? getIntent().getStringExtra("go") : null;
        web.loadUrl(START + (g != null && !g.isEmpty() ? "#" + g : ""));
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        String g = i.getStringExtra("go");
        if (g == null || g.isEmpty()) return;
        if (loaded) go(g); else pendingGo = g;
    }

    private void go(String g) {
        web.evaluateJavascript("window.mhGo&&mhGo(" + org.json.JSONObject.quote(g) + ")", null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) web.evaluateJavascript("window.pushNative&&pushNative()", null);
        Widgets.updateAll(this);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] res) {
        super.onRequestPermissionsResult(code, p, res);
        if (code == 8 && geoCb != null) {
            boolean ok = false;
            for (int r : res) if (r == PackageManager.PERMISSION_GRANTED) ok = true;
            geoCb.invoke(geoOrigin, ok, false);
            geoCb = null;
        }
        if (code == 7) {
            boolean ok = res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED;
            web.evaluateJavascript("window.mhNotifResult&&mhNotifResult(" + ok + ")", null);
        }
    }

    class Bridge {
        @JavascriptInterface
        public void sync(String json) {
            Store.save(MainActivity.this, json);
            Widgets.updateAll(MainActivity.this);
            Reminders.schedule(MainActivity.this);
        }

        @JavascriptInterface
        public boolean notifAllowed() { return Notif.allowed(MainActivity.this); }

        @JavascriptInterface
        public void notify(String title, String body, String tag) { Notif.show(MainActivity.this, title, body, tag, "siguiente"); }

        @JavascriptInterface
        public void requestNotif() {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
                } else {
                    boolean ok = Notif.allowed(MainActivity.this);
                    if (!ok) {
                        try {
                            Intent i = new Intent("android.settings.APP_NOTIFICATION_SETTINGS");
                            i.putExtra("android.provider.extra.APP_PACKAGE", getPackageName());
                            startActivity(i);
                        } catch (Exception ignored) {}
                    }
                    web.evaluateJavascript("window.mhNotifResult&&mhNotifResult(" + ok + ")", null);
                }
            });
        }
    }
}
