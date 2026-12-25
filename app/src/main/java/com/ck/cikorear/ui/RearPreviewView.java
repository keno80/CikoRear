package com.ck.cikorear.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ck.cikorear.R;
import com.ck.cikorear.bridge.LyricInfoParser;
import com.ck.cikorear.config.RearSettings;
import com.ck.cikorear.overlay.FoliaRender;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;

/**
 * Always-on rear-screen preview card for the settings page. It runs the very same bundled Folia
 * engine ({@code assets/engine/index.html}) that the in-process overlay serves on the secondary
 * display, feeds it a looping bilingual demo track, and draws the Xiaomi 17 Pro Max camera cutout
 * on top so the user can see the real composition while adjusting any setting.
 */
public final class RearPreviewView extends FrameLayout {

    private static final String TAG = "ciko.rear.preview";

    private static final String HOST = "folia.local";
    private static final String START_URL = "https://folia.local/index.html";

    /** Xiaomi 17 Pro Max rear panel: 976 x 596 px. */
    private static final float PANEL_WIDTH = 976f;
    private static final float PANEL_HEIGHT = 596f;
    private static final float ASPECT = PANEL_HEIGHT / PANEL_WIDTH;
    /** Measured on the device: left camera cutout ≈ 296 / 976. */
    private static final float SAFE_LEFT = 296f / PANEL_WIDTH;

    private static final long TICK_MS = 100L;
    private static final int FPS_AOD = 12;
    private static final long AUTO_HIDE_MS = 3500L;
    private static final long AUTO_HIDE_EXPANDED_MS = 7000L;
    private static final long CONTROLS_FADE_MS = 180L;
    private static final double DEMO_LOOP_SECONDS = 16.0;
    private static final double[] DEMO_LINE_STARTS = {0.0, 4.0, 8.0, 12.0};

    private static final String DEMO_TITLE = "栖歌 · 背屏演示";
    private static final String DEMO_ARTIST = "栖歌";
    private static final String DEMO_SONG_ID = "ciko-rear-preview";
    private static final String DEMO_LYRIC_INFO = buildDemoLyricInfo();

    private final Handler main = new Handler(Looper.getMainLooper());

    private WebView webView;
    private CameraLayer cameraLayer;
    private CornerTransportView cornerTransport;
    private LinearLayout aodToggle;
    private TextView aodLabel;
    private ImageView aodIcon;
    private final FoliaBridge bridge = new FoliaBridge();

    private RearSettings settings = RearSettings.defaults();
    private boolean engineBooted;
    private boolean resumed = true;
    private boolean ticking;
    private boolean playing = true;
    /** Preview-only AOD switch; never changes the persisted {@link RearSettings}. */
    private boolean previewAod;
    private boolean controlsRevealed;
    private boolean tapDownOutside;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean touchActive;

    private double position = 0.4;
    private long revision;
    private long clockRevision;

    private String trackKey = "";
    private String trackJson = "{}";
    private String settingsJson = "{}";
    private String coverUrl;
    private int radiusPx;

    private final Runnable hideControlsRunnable = this::hideAutoControls;

    public RearPreviewView(Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClickable(true);
        radiusPx = dp(24);
        setBackground(hardwareBackground(context));
        setClipToOutline(true);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        setElevation(dp(6));

        buildControls(context);
        cameraLayer = new CameraLayer(context);
        addView(cameraLayer, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        createWebView(context);
    }

    // ---------------------------------------------------------------- public API

    /** Re-render immediately with the latest settings; no need to change track or re-enter. */
    public void applySettings(RearSettings next) {
        if (next == null) {
            return;
        }
        boolean translationChanged = next.showTranslation != settings.showTranslation;
        boolean autoHideChanged = next.autoHideControls != settings.autoHideControls;
        boolean controlsChanged = next.showNativeControls != settings.showNativeControls;
        settings = next;
        if (translationChanged) {
            trackKey = "";
        }
        if (autoHideChanged || controlsChanged) {
            controlsRevealed = next.showNativeControls && !previewAod;
        }
        settingsJson = "{}";
        updateControlsVisibility();
        updateAodToggle();
        if (cameraLayer != null) {
            cameraLayer.invalidate();
        }
        pushFrame();
    }

    public void onResume() {
        resumed = true;
        FoliaRender.power(webView, true);
        startTicker();
        pushFrame();
    }

    public void onPause() {
        resumed = false;
        stopTicker();
        FoliaRender.power(webView, false);
    }

    public void release() {
        stopTicker();
        cancelAutoHide();
        if (cornerTransport != null) {
            cornerTransport.collapseImmediate();
        }
        if (webView != null) {
            removeView(webView);
            webView.destroy();
            webView = null;
        }
    }

    // ---------------------------------------------------------------- layout

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED) {
            width = getSuggestedMinimumWidth();
        }
        if (width <= 0) {
            width = Math.round(PANEL_WIDTH);
        }
        int height = Math.round(width * ASPECT);
        super.onMeasure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && (w != oldw || h != oldh)) {
            evaluateJavascript("window.FoliaViewport&&window.FoliaViewport.resize(" + w + "," + h + ")");
            // Force buildSettingsJson() to run again so the engine re-reads the cutout box.
            settingsJson = "{}";
            pushFrame();
        }
    }

    private GradientDrawable hardwareBackground(Context context) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(0xFF05070A);
        drawable.setCornerRadius(dp(24));
        drawable.setStroke(Math.max(1, dp(1)), 0x33FFFFFF);
        return drawable;
    }

    // ---------------------------------------------------------------- native controls

    private void buildControls(Context context) {
        Drawable playIcon = context.getDrawable(R.drawable.ic_play_arrow);
        Drawable pauseIcon = context.getDrawable(R.drawable.ic_pause);
        Drawable previousIcon = context.getDrawable(R.drawable.ic_skip_previous);
        Drawable nextIcon = context.getDrawable(R.drawable.ic_skip_next);

        cornerTransport = new CornerTransportView(context, 40f, 20f, 34f, 17f,
                playIcon, pauseIcon, previousIcon, nextIcon);
        cornerTransport.setVisibility(GONE);
        cornerTransport.setAlpha(0f);
        LayoutParams fabParams = new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        fabParams.rightMargin = dp(14);
        fabParams.bottomMargin = dp(12);
        cornerTransport.setLayoutParams(fabParams);
        cornerTransport.setListener(new CornerTransportView.Listener() {
            @Override
            public void onPlayToggle() {
                transport("toggle");
            }

            @Override
            public void onSkip(String action) {
                transport(action);
            }

            @Override
            public void onInteraction() {
                resetAutoHide();
            }
        });
        addView(cornerTransport);

        aodToggle = new LinearLayout(context);
        aodToggle.setOrientation(LinearLayout.HORIZONTAL);
        aodToggle.setGravity(Gravity.CENTER_VERTICAL);
        aodToggle.setPadding(dp(11), dp(6), dp(11), dp(6));
        aodToggle.setClickable(true);
        aodIcon = Ui.icon(context, R.drawable.ic_aod, Color.WHITE, 14f);
        aodToggle.addView(aodIcon);
        aodLabel = Ui.text(context, "亮屏预览", 11f, Color.WHITE, Ui.semibold());
        aodLabel.setPadding(dp(6), 0, 0, 0);
        aodToggle.addView(aodLabel);
        updateAodToggle();

        LayoutParams toggleParams = new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        toggleParams.topMargin = dp(12);
        toggleParams.rightMargin = dp(12);
        aodToggle.setLayoutParams(toggleParams);
        aodToggle.setOnClickListener(v -> togglePreviewAod());
        addView(aodToggle);
    }

    /** Never let the engine paint its own control glass; the native UI owns all controls. */
    private void suppressEngineControls() {
        FoliaRender.controls(webView, "{\"visible\":false}");
    }

    private void updateControlsVisibility() {
        boolean allowed = settings.showNativeControls && !previewAod;
        if (!allowed) {
            cancelAutoHide();
            controlsRevealed = false;
            showControls(false, cornerTransport != null && cornerTransport.isExpanded());
            return;
        }
        if (settings.autoHideControls) {
            if (controlsRevealed) {
                showControls(true, false);
                scheduleAutoHide();
            } else {
                showControls(false, false);
            }
        } else {
            cancelAutoHide();
            controlsRevealed = true;
            showControls(true, false);
        }
    }

    private void showControls(boolean visible, boolean animated) {
        main.removeCallbacks(hideControlsRunnable);
        suppressEngineControls();
        if (cornerTransport == null) {
            return;
        }
        cornerTransport.animate().cancel();
        if (visible) {
            cornerTransport.setVisibility(VISIBLE);
            if (animated) {
                cornerTransport.animate().alpha(1f).setDuration(CONTROLS_FADE_MS).start();
            } else {
                cornerTransport.setAlpha(1f);
            }
        } else {
            cornerTransport.setExpanded(false, animated);
            if (animated) {
                cornerTransport.animate().alpha(0f).setDuration(CONTROLS_FADE_MS)
                        .withEndAction(() -> {
                            if (cornerTransport.getAlpha() < 0.01f) {
                                cornerTransport.setVisibility(GONE);
                            }
                        }).start();
            } else {
                cornerTransport.setAlpha(0f);
                cornerTransport.setVisibility(GONE);
            }
        }
    }

    private void scheduleAutoHide() {
        main.removeCallbacks(hideControlsRunnable);
        if (controlsRevealed && settings.showNativeControls
                && settings.autoHideControls && !previewAod) {
            long delay = cornerTransport != null && cornerTransport.isExpanded()
                    ? AUTO_HIDE_EXPANDED_MS : AUTO_HIDE_MS;
            main.postDelayed(hideControlsRunnable, delay);
        }
    }

    private void hideAutoControls() {
        controlsRevealed = false;
        showControls(false, true);
    }

    private void cancelAutoHide() {
        main.removeCallbacks(hideControlsRunnable);
    }

    private void resetAutoHide() {
        if (controlsRevealed && settings.autoHideControls) {
            scheduleAutoHide();
        }
    }

    private void togglePreviewAod() {
        previewAod = !previewAod;
        if (!previewAod) {
            controlsRevealed = settings.showNativeControls;
        }
        settingsJson = "{}";
        updateAodToggle();
        updateControlsVisibility();
        pushFrame();
    }

    private void updateAodToggle() {
        if (aodToggle == null) {
            return;
        }
        aodLabel.setText(previewAod ? "AOD 预览" : "亮屏预览");
        GradientDrawable pill = Ui.pill(getContext(),
                previewAod ? 0xCC1B4D42 : 0x9911161C, 16f);
        pill.setStroke(Math.max(1, dp(1)), 0x44FFFFFF);
        aodToggle.setBackground(pill);
        aodIcon.setImageTintList(android.content.res.ColorStateList.valueOf(
                previewAod ? 0xFFCCF2E6 : 0xFFE8EEF2));
    }

    // ---------------------------------------------------------------- touch

    /** Mirrors the live overlay: only short blank-area taps are observed, no swipe interception. */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            touchActive = true;
            tapDownOutside = !insideTransport(event) && !insideAodToggle(event);
        } else if (action == MotionEvent.ACTION_MOVE && touchActive && tapDownOutside) {
            if (Math.abs(event.getX() - downX) > touchSlop
                    || Math.abs(event.getY() - downY) > touchSlop) {
                tapDownOutside = false;
            }
        } else if (action == MotionEvent.ACTION_UP) {
            boolean tap = touchActive && tapDownOutside
                    && !insideTransport(event) && !insideAodToggle(event);
            touchActive = false;
            tapDownOutside = false;
            boolean handled = super.dispatchTouchEvent(event);
            if (tap) {
                handleBlankTap();
            }
            return handled;
        } else if (action == MotionEvent.ACTION_CANCEL) {
            touchActive = false;
            tapDownOutside = false;
        }
        return super.dispatchTouchEvent(event);
    }

    /** Mirrors the live overlay's blank-tap consumption so auto-hide controls can be summoned. */
    private boolean needsBlankTap() {
        CornerTransportView view = cornerTransport;
        return (view != null && view.isExpanded())
                || (settings.showNativeControls && !previewAod && settings.autoHideControls);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return needsBlankTap() || super.onTouchEvent(event);
    }

    private boolean insideTransport(MotionEvent event) {
        CornerTransportView view = cornerTransport;
        if (view == null || view.getVisibility() != VISIBLE || view.getAlpha() < 0.5f) {
            return false;
        }
        return view.hitTest(event.getX() - view.getLeft(), event.getY() - view.getTop());
    }

    private boolean insideAodToggle(MotionEvent event) {
        return aodToggle != null && hitRectContains(aodToggle, event);
    }

    private boolean hitRectContains(View view, MotionEvent event) {
        android.graphics.Rect rect = new android.graphics.Rect();
        view.getHitRect(rect);
        return rect.contains((int) event.getX(), (int) event.getY());
    }

    private void handleBlankTap() {
        if (cornerTransport != null && cornerTransport.isExpanded()) {
            cornerTransport.setExpanded(false, true);
            return;
        }
        if (!settings.autoHideControls || !settings.showNativeControls || previewAod) {
            return;
        }
        controlsRevealed = !controlsRevealed;
        if (controlsRevealed) {
            showControls(true, true);
            scheduleAutoHide();
        } else {
            showControls(false, true);
        }
    }

    private void transport(String action) {
        switch (action) {
            case "previous":
                skip(false);
                break;
            case "next":
                skip(true);
                break;
            case "play":
                playing = true;
                pushFrame();
                break;
            case "pause":
                playing = false;
                pushFrame();
                break;
            default:
                playing = !playing;
                pushFrame();
                break;
        }
    }

    private void skip(boolean forward) {
        int index = 0;
        for (int i = 0; i < DEMO_LINE_STARTS.length; i++) {
            if (position >= DEMO_LINE_STARTS[i] - 0.01) {
                index = i;
            }
        }
        if (forward) {
            index = Math.min(DEMO_LINE_STARTS.length - 1, index + 1);
        } else {
            index = Math.max(0, index - 1);
        }
        position = DEMO_LINE_STARTS[index];
        clockRevision++;
        pushFrame();
    }

    // ---------------------------------------------------------------- camera cutout

    /** Draws the two rear camera lenses inside the left cutout region, above the engine. */
    private final class CameraLayer extends View {

        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CameraLayer(Context context) {
            super(context);
            setWillNotDraw(false);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            bodyPaint.setStyle(Paint.Style.FILL);
            bodyPaint.setColor(0xFF090C10);

            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(Math.max(1f, dp(2)));

            innerPaint.setStyle(Paint.Style.FILL);
            innerPaint.setColor(0xFF04060A);

            haloPaint.setStyle(Paint.Style.STROKE);
            haloPaint.setStrokeWidth(Math.max(1f, dp(1)));
            haloPaint.setColor(0x38FFFFFF);

            highlightPaint.setStyle(Paint.Style.FILL);
            highlightPaint.setColor(0x66A9C7E8);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            // Transparent to touch: taps fall through to the engine board and the transport bar.
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) {
                return;
            }
            float region = width * SAFE_LEFT;
            float centerX = region * 0.5f;
            float radius = region * 0.27f;
            float gap = radius * 2.5f;
            drawLens(canvas, centerX, height * 0.5f - gap * 0.5f, radius);
            drawLens(canvas, centerX, height * 0.5f + gap * 0.5f, radius);
        }

        private void drawLens(Canvas canvas, float cx, float cy, float radius) {
            canvas.drawCircle(cx, cy, radius + dp(2), haloPaint);

            RadialGradient glass = new RadialGradient(cx, cy, radius,
                    new int[]{0xFF12161C, 0xFF06080C, 0xFF000000},
                    new float[]{0f, 0.72f, 1f}, Shader.TileMode.CLAMP);
            Paint body = new Paint(bodyPaint);
            body.setShader(glass);
            canvas.drawCircle(cx, cy, radius, body);

            SweepGradient ring = new SweepGradient(cx, cy,
                    new int[]{0xFF2A2F36, 0xFF5C6670, 0xFF1B1F24, 0xFF2A2F36}, null);
            Paint ringPaintLocal = new Paint(ringPaint);
            ringPaintLocal.setShader(ring);
            canvas.drawCircle(cx, cy, radius - dp(1), ringPaintLocal);

            canvas.drawCircle(cx, cy, radius * 0.6f, innerPaint);
            canvas.drawCircle(cx - radius * 0.22f, cy - radius * 0.24f,
                    radius * 0.16f, highlightPaint);
        }
    }

    // ---------------------------------------------------------------- web view

    private void createWebView(Context context) {
        WebView view = new WebView(context);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.setAlpha(0f);
        view.setVerticalScrollBarEnabled(false);
        view.setHorizontalScrollBarEnabled(false);
        view.setOverScrollMode(OVER_SCROLL_NEVER);

        WebSettings webSettings = view.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);
        webSettings.setMediaPlaybackRequiresUserGesture(false);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        // index.html declares its viewport in physical panel pixels; the wide viewport keeps the
        // engine's 976 px board from being re-laid out at CSS density.
        webSettings.setUseWideViewPort(true);
        webSettings.setSupportMultipleWindows(false);

        view.setLayerType(View.LAYER_TYPE_NONE, null);
        view.addJavascriptInterface(bridge, "FoliaBridge");
        view.setWebViewClient(new EngineClient());
        view.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                if (message != null && message.messageLevel()
                        == android.webkit.ConsoleMessage.MessageLevel.ERROR) {
                    Log.w(TAG, "engine console: " + message.message());
                }
                return true;
            }
        });

        webView = view;
        engineBooted = false;
        LayoutParams params = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        addView(view, 0, params);
        view.loadUrl(START_URL);
    }

    private final class EngineClient extends WebViewClient {

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view,
                                                          WebResourceRequest request) {
            return serveAsset(request == null ? null : request.getUrl());
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            Log.w(TAG, "engine renderer gone; recreating");
            removeView(view);
            view.destroy();
            webView = null;
            engineBooted = false;
            createWebView(getContext());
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
        try (InputStream in = getContext().getAssets().open(entryName)) {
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
        if (lower.endsWith(".wasm")) {
            return "application/wasm";
        }
        return "application/octet-stream";
    }

    private void evaluateJavascript(String script) {
        WebView view = webView;
        if (view == null) {
            return;
        }
        try {
            view.evaluateJavascript(script, null);
        } catch (Throwable ignored) {
            // Torn down between frames; the next tick recreates it.
        }
    }

    // ---------------------------------------------------------------- frames

    private void startTicker() {
        if (ticking) {
            return;
        }
        ticking = true;
        main.post(tick);
    }

    private void stopTicker() {
        ticking = false;
        main.removeCallbacks(tick);
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!ticking) {
                return;
            }
            if (playing) {
                position += TICK_MS / 1000.0;
                if (position >= DEMO_LOOP_SECONDS) {
                    position -= DEMO_LOOP_SECONDS;
                    clockRevision++;
                }
            }
            pushFrame();
            main.postDelayed(this, TICK_MS);
        }
    };

    private void pushFrame() {
        WebView view = webView;
        if (view == null || !engineBooted) {
            return;
        }
        try {
            if (trackKey.isEmpty()) {
                LyricInfoParser.Result parsed = LyricInfoParser.parse(
                        DEMO_LYRIC_INFO, settings.showTranslation);
                trackJson = LyricInfoParser.toTrackJson(
                        parsed, coverDataUrl(), DEMO_TITLE, DEMO_ARTIST, DEMO_SONG_ID).toString();
                trackKey = settings.showTranslation + "|" + trackJson.length();
            }
            if (settingsJson.equals("{}")) {
                settingsJson = buildSettingsJson().toString();
            }
            String payload = "{\"revision\":" + (++revision)
                    + ",\"playing\":" + playing
                    + ",\"position\":" + number(position)
                    + ",\"speed\":1"
                    + ",\"sentAt\":" + System.currentTimeMillis()
                    + ",\"clockRevision\":" + clockRevision
                    + ",\"connected\":true"
                    + ",\"demo\":false"
                    + ",\"track\":" + trackJson
                    + ",\"settings\":" + settingsJson
                    + "}";
            FoliaRender.accept(view, payload);
            if (cornerTransport != null) {
                cornerTransport.setPlaying(playing);
                cornerTransport.setProgress((float) (position / DEMO_LOOP_SECONDS));
            }
        } catch (Throwable t) {
            Log.w(TAG, "frame push failed: " + t);
        }
    }

    private JSONObject buildSettingsJson() {
        JSONObject json = new JSONObject();
        boolean aod = previewAod;
        try {
            json.put("style", settings.style);
            json.put("background", settings.background);
            json.put("fps", aod ? FPS_AOD : settings.fps);
            json.put("aod", aod);
            json.put("offsetMs", settings.offsetMs);
            json.put("textScale", (double) settings.textScale);
            json.put("reducedMotion", settings.reducedMotion);
            // The engine's own three-button bar is never allowed; the native UI owns controls.
            json.put("nativeControls", true);
            json.put("tunings", settings.tuningsObject());
            json.put("readingBox", readingBox());
        } catch (Throwable ignored) {
            // Primitive values only.
        }
        return json;
    }

    private JSONObject readingBox() {
        JSONObject box = new JSONObject();
        try {
            box.put("left", (double) SAFE_LEFT);
            box.put("top", 0.0);
            box.put("right", 1.0);
            box.put("bottom", 1.0);
        } catch (Throwable ignored) {
            // Primitive values only.
        }
        return box;
    }

    // ---------------------------------------------------------------- demo content

    /** Gradient 128x128 cover so cover-driven backgrounds (monet/common) render truthfully. */
    private String coverDataUrl() {
        if (coverUrl != null) {
            return coverUrl;
        }
        try {
            int size = 128;
            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setShader(new LinearGradient(0, 0, size, size,
                    new int[]{0xFF7C4DFF, 0xFF1E88E5, 0xFF00E0A0},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, size, size, paint);

            Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
            glow.setShader(new RadialGradient(size * 0.74f, size * 0.24f, size * 0.62f,
                    new int[]{0x99FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, size, size, glow);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 90, out);
            bitmap.recycle();
            coverUrl = "data:image/webp;base64,"
                    + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable t) {
            Log.w(TAG, "cover encode failed: " + t);
            coverUrl = "";
        }
        return coverUrl;
    }

    private static String buildDemoLyricInfo() {
        String[][] lines = {
                {"夜色在窗外慢慢苏醒", "Night is slowly waking outside the window"},
                {"微光落在你的侧脸", "A glimmer falls across your profile"},
                {"这一刻时间安静下来", "At this moment time falls quiet"},
                {"让音乐在背面发生", "Let the music happen on the back"},
        };
        double lineSpan = 3.6;
        StringBuilder raw = new StringBuilder();
        StringBuilder translation = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String text = lines[i][0];
            double start = DEMO_LINE_STARTS[i];
            raw.append('[').append(timestamp(start)).append(']');
            int count = text.length();
            for (int j = 0; j < count; j++) {
                double at = start + lineSpan * j / count;
                raw.append('<').append(timestamp(at)).append('>').append(text.charAt(j));
            }
            if (i == lines.length - 1) {
                raw.append('<').append(timestamp(DEMO_LOOP_SECONDS)).append('>');
            }
            raw.append('\n');
            translation.append('[').append(timestamp(start)).append(']')
                    .append(lines[i][1]).append('\n');
        }
        JSONObject json = new JSONObject();
        try {
            json.put("songName", DEMO_TITLE);
            json.put("artist", DEMO_ARTIST);
            json.put("songId", DEMO_SONG_ID);
            json.put("rawLyric", raw.toString());
            json.put("translation", translation.toString());
        } catch (Throwable ignored) {
            // Plain string values only.
        }
        return json.toString();
    }

    private static String timestamp(double seconds) {
        int minutes = (int) (seconds / 60);
        double rest = seconds - minutes * 60.0;
        return String.format(Locale.US, "%d:%06.3f", minutes, rest);
    }

    private static String number(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        return Double.toString(value);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------- bridge

    /** Engine -> host callbacks, mirroring {@code RearOverlayView.FoliaBridge}. */
    public final class FoliaBridge {

        @JavascriptInterface
        public String viewport() {
            int width = getWidth();
            int height = getHeight();
            if (width <= 0 || height <= 0) {
                width = Math.round(PANEL_WIDTH);
                height = Math.round(PANEL_HEIGHT);
            }
            return "{\"width\":" + width + ",\"height\":" + height + "}";
        }

        @JavascriptInterface
        public void boot(String json) {
            Log.i(TAG, "engine boot " + json);
            main.post(() -> {
                engineBooted = true;
                WebView view = webView;
                if (view == null) {
                    return;
                }
                FoliaRender.power(view, resumed);
                suppressEngineControls();
                controlsRevealed = settings.showNativeControls && !previewAod;
                updateControlsVisibility();
                pushFrame();
            });
        }

        @JavascriptInterface
        public void ready(String styles) {
            Log.i(TAG, "engine ready: " + styles);
            main.post(() -> {
                WebView view = webView;
                if (view != null) {
                    view.setBackgroundColor(Color.BLACK);
                    view.animate().alpha(1f).setDuration(220).start();
                }
                suppressEngineControls();
                pushFrame();
            });
        }

        @JavascriptInterface
        public void error(String message) {
            Log.e(TAG, "engine error: " + message);
        }

        @JavascriptInterface
        public void control(String action, String value) {
            main.post(() -> transport(action == null ? "" : action));
        }

        @JavascriptInterface
        public void tuning(String json) {
            Log.i(TAG, "engine tuning " + json);
        }

        @JavascriptInterface
        public String parameters() {
            return settings.tuningsObject().toString();
        }
    }
}
