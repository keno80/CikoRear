package com.ck.cikorear.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Outline;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ck.cikorear.config.RearSettings;
import com.ck.cikorear.overlay.FoliaRender;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;

/**
 * Per-style parameter sheet. Hosts the engine's own {@code ?parameters} panel from bundled assets
 * at a phone-native viewport so the controls stay legible, and mirrors every {@code tuning(json)}
 * callback to the main thread so the settings page persists immediately and the live preview
 * re-renders while sliders move.
 */
public final class StyleTuningSheet {

    private static final String TAG = "ciko.rear.tuning";
    private static final String HOST = "folia.local";
    private static final String PARAMETERS_URL = "https://folia.local/index.html?parameters";
    private static final float PANEL_RADIUS_DP = 20f;
    private static final float PANEL_HEIGHT_RATIO = 0.62f;

    public interface OnTuningsChange {
        void onChange(String json);
    }

    public static Dialog show(Activity activity, Palette palette, RearSettings settings,
                              OnTuningsChange onTuningsChange) {
        return new StyleTuningSheet(activity, palette, settings, onTuningsChange).open();
    }

    private final Activity activity;
    private final Palette palette;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final OnTuningsChange onTuningsChange;
    private final Bridge bridge = new Bridge();

    private RearSettings settings;
    private WebView webView;
    private long revision;

    private StyleTuningSheet(Activity activity, Palette palette, RearSettings settings,
                             OnTuningsChange onTuningsChange) {
        this.activity = activity;
        this.palette = palette;
        this.settings = settings == null ? RearSettings.defaults() : settings;
        this.onTuningsChange = onTuningsChange;
    }

    private Dialog open() {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.shape(activity, palette.surfaceContainer,
                new float[]{28f, 28f, 0f, 0f}));
        root.setPadding(0, Ui.dp(activity, 8), 0, Ui.dp(activity, 14));
        root.addView(OptionSheet.dragHandle(activity, palette));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(Ui.dp(activity, 24), Ui.dp(activity, 6),
                Ui.dp(activity, 20), Ui.dp(activity, 12));

        TextView title = Ui.text(activity,
                RearSettings.styleLabel(settings.style) + " · 专属参数",
                20f, palette.onSurface, Ui.semibold());
        title.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        TextView done = Ui.text(activity, "完成", 14f, palette.onPrimaryContainer, Ui.semibold());
        done.setBackground(Ui.pill(activity, palette.primaryContainer, 18f));
        done.setGravity(Gravity.CENTER);
        done.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 7),
                Ui.dp(activity, 16), Ui.dp(activity, 7));
        header.addView(done);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int radius = Ui.dp(activity, PANEL_RADIUS_DP);
        FrameLayout clip = new FrameLayout(activity);
        clip.setBackground(Ui.pill(activity, 0xFF0B1020, PANEL_RADIUS_DP));
        clip.setClipToOutline(true);
        clip.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        int panelHeight = Math.round(activity.getResources().getDisplayMetrics().heightPixels
                * PANEL_HEIGHT_RATIO);
        LinearLayout.LayoutParams clipParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, panelHeight);
        clipParams.leftMargin = Ui.dp(activity, 20);
        clipParams.rightMargin = Ui.dp(activity, 20);
        root.addView(clip, clipParams);

        WebView view = new WebView(activity);
        view.setBackgroundColor(0xFF0B1020);
        view.setAlpha(0f);
        view.setVerticalScrollBarEnabled(false);
        view.setHorizontalScrollBarEnabled(false);
        view.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings webSettings = view.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        // This panel is read on the phone's settings page, not on the 976 px rear panel: keep the
        // native CSS viewport so the engine's parameter sliders and labels stay crisp and legible.
        webSettings.setUseWideViewPort(false);
        webSettings.setSupportMultipleWindows(false);

        view.setLayerType(View.LAYER_TYPE_NONE, null);
        view.addJavascriptInterface(bridge, "FoliaBridge");
        view.setWebViewClient(new ParametersClient());
        view.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                if (message != null && message.messageLevel()
                        == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                    Log.w(TAG, "parameters console: " + message.message());
                }
                return true;
            }
        });
        webView = view;
        clip.addView(view, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final Dialog dialog = OptionSheet.baseDialog(activity, palette, root, d -> {
            main.removeCallbacksAndMessages(null);
            WebView current = webView;
            webView = null;
            if (current != null) {
                try {
                    current.removeJavascriptInterface("FoliaBridge");
                } catch (Throwable ignored) {
                    // WebView already torn down.
                }
                current.destroy();
            }
        });
        done.setOnClickListener(v -> dialog.dismiss());
        view.loadUrl(PARAMETERS_URL);
        return dialog;
    }

    private void pushState() {
        WebView view = webView;
        if (view == null) {
            return;
        }
        JSONObject settingsJson = new JSONObject();
        JSONObject track = new JSONObject();
        JSONObject payload = new JSONObject();
        try {
            settingsJson.put("style", settings.style);
            settingsJson.put("background", settings.background);
            settingsJson.put("fps", settings.fps);
            settingsJson.put("aod", false);
            settingsJson.put("offsetMs", settings.offsetMs);
            settingsJson.put("textScale", (double) settings.textScale);
            settingsJson.put("reducedMotion", settings.reducedMotion);
            settingsJson.put("nativeControls", true);
            settingsJson.put("tunings", settings.tuningsObject());

            track.put("id", "ciko-style-tuning");
            track.put("title", "");
            track.put("artist", "");
            track.put("duration", 0);
            track.put("liveText", false);
            track.put("timed", false);
            track.put("lines", new org.json.JSONArray());

            payload.put("revision", ++revision);
            payload.put("playing", false);
            payload.put("position", 0);
            payload.put("speed", 1);
            payload.put("sentAt", System.currentTimeMillis());
            payload.put("clockRevision", 0);
            payload.put("connected", true);
            payload.put("demo", false);
            payload.put("track", track);
            payload.put("settings", settingsJson);
        } catch (Throwable t) {
            Log.w(TAG, "state build failed: " + t);
            return;
        }
        FoliaRender.accept(view, payload.toString());
        FoliaRender.controls(view, "{\"visible\":false}");
    }

    private final class ParametersClient extends WebViewClient {

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view,
                                                          WebResourceRequest request) {
            return serveAsset(request == null ? null : request.getUrl());
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            Log.w(TAG, "parameters renderer gone");
            return true;
        }
    }

    private WebResourceResponse serveAsset(Uri uri) {
        if (uri == null || !HOST.equals(uri.getHost())) {
            return null;
        }
        String path = uri.getPath();
        if (path == null || path.isEmpty() || "/".equals(path)) {
            path = "/index.html";
        }
        byte[] data = readAsset("engine" + path);
        String mime = mimeType(path);
        if (data == null) {
            Log.w(TAG, "asset missing: " + path);
            return new WebResourceResponse("text/plain", "UTF-8",
                    new ByteArrayInputStream(new byte[0]));
        }
        return new WebResourceResponse(mime, "UTF-8", new ByteArrayInputStream(data));
    }

    private byte[] readAsset(String entryName) {
        try (InputStream in = activity.getAssets().open(entryName)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toByteArray();
        } catch (Throwable t) {
            return null;
        }
    }

    private static String mimeType(String path) {
        String lower = path.toLowerCase(Locale.US);
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) {
            return "text/javascript";
        }
        if (lower.endsWith(".css")) {
            return "text/css";
        }
        if (lower.endsWith(".html") || lower.endsWith(".htm")) {
            return "text/html";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".svg")) {
            return "image/svg+xml";
        }
        if (lower.endsWith(".woff2")) {
            return "font/woff2";
        }
        if (lower.endsWith(".woff")) {
            return "font/woff";
        }
        if (lower.endsWith(".ttf")) {
            return "font/ttf";
        }
        if (lower.endsWith(".json") || lower.endsWith(".webmanifest")) {
            return "application/json";
        }
        return "application/octet-stream";
    }

    /** Engine -> host callbacks for the parameters page. */
    private final class Bridge {

        @JavascriptInterface
        public String viewport() {
            WebView view = webView;
            int width = view == null ? 0 : view.getWidth();
            int height = view == null ? 0 : view.getHeight();
            return "{\"width\":" + width + ",\"height\":" + height + "}";
        }

        @JavascriptInterface
        public void boot(String json) {
            Log.i(TAG, "parameters boot " + json);
            main.post(StyleTuningSheet.this::pushState);
        }

        @JavascriptInterface
        public void ready(String styles) {
            main.post(() -> {
                WebView view = webView;
                if (view != null) {
                    view.animate().alpha(1f).setDuration(180).start();
                }
                pushState();
            });
        }

        @JavascriptInterface
        public void error(String message) {
            Log.w(TAG, "parameters error: " + message);
        }

        @JavascriptInterface
        public void control(String action, String value) {
            // The parameters page does not trigger transport actions.
        }

        @JavascriptInterface
        public void tuning(String json) {
            main.post(() -> {
                settings = settings.withTuningsJson(json);
                if (onTuningsChange != null) {
                    onTuningsChange.onChange(json);
                }
            });
        }

        @JavascriptInterface
        public String parameters() {
            return settings.tuningsObject().toString();
        }
    }
}
