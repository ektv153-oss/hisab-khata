package com.isfaq.hisabkhata;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/**
 * হিসাব খাতা app — a thin shell around the website.
 *
 * The website lives on GitHub Pages, so updating the website
 * (push to GitHub) updates this app automatically. No reinstall.
 */
public class MainActivity extends AppCompatActivity {

    // ============================================================
    //  ★★★  এখানে তোমার GitHub Pages লিংক বসাও  ★★★
    //  USERNAME-এর জায়গায় তোমার GitHub ইউজারনেম লেখো।
    //  যেমন: https://isfaq123.github.io/hisab-khata/
    // ============================================================
    private static final String SITE_URL = "https://USERNAME.github.io/hisab-khata/";

    private WebView webView;
    private SwipeRefreshLayout refresh;
    private LinearLayout offlineBox;
    private ProgressBar spinner;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#166534")); // splash colour

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);      // হিসাব (localStorage) সেভ থাকার জন্য
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);

        spinner = new ProgressBar(this);
        FrameLayout.LayoutParams spinLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        spinLp.gravity = Gravity.CENTER;

        offlineBox = buildOfflineBox();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                spinner.setVisibility(View.GONE);
                refresh.setRefreshing(false);
                offlineBox.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request.isForMainFrame()) {
                    spinner.setVisibility(View.GONE);
                    refresh.setRefreshing(false);
                    webView.setVisibility(View.GONE);
                    offlineBox.setVisibility(View.VISIBLE);
                }
            }
        });

        refresh = new SwipeRefreshLayout(this);
        refresh.setColorSchemeColors(Color.parseColor("#166534"));
        refresh.addView(webView);
        refresh.setOnRefreshListener(() -> webView.reload());

        root.addView(refresh, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(spinner, spinLp);
        root.addView(offlineBox, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(SITE_URL);
        }
    }

    private LinearLayout buildOfflineBox() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Color.parseColor("#f3f7f1"));
        box.setPadding(64, 64, 64, 64);
        box.setVisibility(View.GONE);

        TextView title = new TextView(this);
        title.setText("ইন্টারনেট নেই");
        title.setTextSize(22);
        title.setTextColor(Color.parseColor("#1a2e22"));
        title.setGravity(Gravity.CENTER);

        TextView msg = new TextView(this);
        msg.setText("হিসাব খাতা খুলতে ইন্টারনেট লাগবে।\nইন্টারনেট চালু করে আবার চেষ্টা করো।");
        msg.setTextSize(15);
        msg.setTextColor(Color.parseColor("#5f7263"));
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(0, 24, 0, 40);

        Button retry = new Button(this);
        retry.setText("আবার চেষ্টা করো");
        retry.setOnClickListener(v -> {
            offlineBox.setVisibility(View.GONE);
            spinner.setVisibility(View.VISIBLE);
            webView.loadUrl(SITE_URL);
        });

        box.addView(title);
        box.addView(msg);
        box.addView(retry);
        return box;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
