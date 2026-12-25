package com.ck.cikorear.overlay;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.LruCache;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import com.ck.cikorear.R;
import com.ck.cikorear.bridge.LyricInfoParser;
import com.ck.cikorear.config.RearSettings;
import com.ck.cikorear.config.SettingsProvider;
import com.ck.cikorear.ui.CornerTransportView;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * In-process WebView overlay mounted on the secondary display's MAML card. It serves the bundled
 * Folia engine from this module's own APK, feeds it {@code FoliaRender.accept(...)} state and
 * renders native transport buttons over the engine's glass board.
 */
public final class RearOverlayView extends FrameLayout {

    public static final String TAG = "ciko.rear.overlay";

    private static final String HOST = "folia.local";
    private static final String START_URL = "https://folia.local/index.html";
    private static final String MODULE_PKG = "com.ck.cikorear";
    private static final String LYRIC_INFO_KEY = "lyricInfo";

    private static final long TICK_MS = 100L;
    /** Slower tick while the panel sits in system AOD: fewer WebView crossings, less power. */
    private static final long TICK_AOD_MS = 500L;
    private static final int FPS_AOD = 12;
    private static final long AUTO_HIDE_MS = 3500L;
    /** While the skip buttons are expanded the whole cluster stays visible longer. */
    private static final long AUTO_HIDE_EXPANDED_MS = 7000L;
    private static final long CONTROLS_FADE_MS = 180L;
    /** Measured on Xiaomi 17 Pro Max: left camera cutout ≈ 296 / 976. */
    private static final float DEFAULT_SAFE_LEFT = 296f / 976f;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final LruCache<String, String> coverCache = new LruCache<>(8);

    private WebView webView;
    private final FoliaBridge bridge = new FoliaBridge();
    private Context moduleContext;
    private CornerTransportView cornerTransport;
    private boolean controlsShown;
    private boolean controlsRevealed;

    private RearSettings settings = RearSettings.defaults();
    private MediaController controller;
    private MediaController callbackController;
    private final MediaController.Callback controllerCallback = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            onMediaEvent();
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            onMediaEvent();
        }

        @Override
        public void onSessionDestroyed() {
            onMediaEvent();
        }
    };
    private String activePackage;
    private boolean active;
    /** Engine mounted the host page and is ready to accept frames (bridge {@code boot}). */
    private boolean engineBooted;
    /** Engine drew its first frame and resumed RAF (bridge {@code ready}). */
    private boolean engineReady;
    private boolean screenOn = true;
    /**
     * System back-screen AOD (MAML {@code enterAod} / {@code exitAod}). The panel stays ON and
     * {@code onPause()} never fires, so this is independent of {@link #screenOn}.
     */
    private boolean inAod;
    private boolean ticking;

    private String trackKey = "";
    private String trackJson = "{}";
    private String settingsJson = "{}";
    private String songId = "";
    private String lastPushedSongId = "";
    private int parsedLineCount;
    private boolean frameLogged;
    private boolean lastPlaying;
    private double lastPushedPosition;
    private long revision;
    private long clockRevision;
    private boolean tapDownOutside;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean touchActive;

    private final Runnable hideControlsRunnable = this::hideAutoControls;

    private ContentObserver settingsObserver;
    private String apkPath;
    private final Object zipLock = new Object();
    private ZipFile cachedApk;

    public RearOverlayView(Context context) {
        super(context);
        setTag(TAG);
        setBackgroundColor(Color.BLACK);
        // Fully transparent to blank-area gestures; only the corner buttons consume touches.
        setClickable(false);
        setVisibility(GONE);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        buildControls(context);
        reloadSettings();
        createWebView(context);
    }

    // ---------------------------------------------------------------- lifecycle

    public void setActive(String pkg, MediaController mediaController) {
        boolean nextActive = "com.ck.ciko".equals(pkg) && mediaController != null;
        boolean controllerChanged = controller != mediaController
                && (controller == null || mediaController == null
                || !controller.getSessionToken().equals(mediaController.getSessionToken()));
        controller = mediaController;
        activePackage = pkg;
        if (nextActive == active && !controllerChanged) {
            return;
        }
        boolean wasActive = active;
        active = nextActive;
        syncControllerCallback();
        setVisibility(active ? VISIBLE : GONE);
        if (active) {
            if (!wasActive) {
                controlsRevealed = settings.showNativeControls && !effectiveAod();
            }
            updateControlsVisibility();
            clockRevision++;
            lastPushedSongId = "";
            settingsJson = "{}";
            if (screenOn) {
                FoliaRender.power(webView, true);
                startTicker();
            }
            pushFrame();
        } else {
            cancelAutoHide();
            controlsRevealed = false;
            updateControlsVisibility();
            stopTicker();
            FoliaRender.power(webView, false);
        }
        Log.i(TAG, "active=" + active + " pkg=" + pkg);
    }

    public boolean isActive() {
        return active && getVisibility() == VISIBLE;
    }

    public String activePackage() {
        return activePackage;
    }

    /** MAML card pause/resume; mirrors screen state for the engine's RAF loop. */
    public void setScreenOn(boolean on) {
        applyScreenState(on);
    }

    /**
     * System AOD transitions arrive as MAML commands while the panel stays ON, so they are tracked
     * separately from {@link #screenOn}. AOD only drops the native transport bar and slows the
     * ticker: {@code power(false)} would freeze the lyrics completely.
     */
    public void setInAod(boolean value) {
        if (inAod == value) {
            return;
        }
        inAod = value;
        settingsJson = "{}";
        Log.i(TAG, "inAod=" + value + " screenOn=" + screenOn);
        if (!active) {
            return;
        }
        controlsRevealed = !value && settings.showNativeControls && !effectiveAod();
        applyAodPresentation();
        if (screenOn) {
            restartTicker();
        }
        if (effectiveAod()) {
            // Entering AOD: the AOD settings must reach the engine now, the next tick is up to
            // 500 ms away.
            pushFrame();
        }
    }

    private boolean effectiveAod() {
        return (inAod || !screenOn) && settings.aodEnabled;
    }

    /**
     * AOD presentation is limited to dropping the native transport bar. The engine keeps full
     * brightness: the panel's AOD luminance is owned by the system's sub-screen doze service, so
     * dimming the WebView here would double-darken it.
     */
    private void applyAodPresentation() {
        updateControlsVisibility();
        if (!effectiveAod()) {
            // Leaving AOD restores full motion; push at once instead of waiting for the next tick.
            pushFrame();
        }
    }

    public void release() {
        stopTicker();
        active = false;
        unregisterControllerCallback();
        unregisterSettingsObserver();
        cancelAutoHide();
        tapDownOutside = false;
        touchActive = false;
        if (cornerTransport != null) {
            cornerTransport.collapseImmediate();
        }
        synchronized (zipLock) {
            if (cachedApk != null) {
                try {
                    cachedApk.close();
                } catch (Throwable ignored) {
                    // Already closed by the runtime.
                }
                cachedApk = null;
            }
        }
        if (webView != null) {
            removeView(webView);
            webView.destroy();
            webView = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        registerSettingsObserver();
        if (active) {
            syncControllerCallback();
            syncTicker(lastPlaying);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopTicker();
        unregisterControllerCallback();
        unregisterSettingsObserver();
        cancelAutoHide();
        tapDownOutside = false;
        touchActive = false;
        if (cornerTransport != null) {
            cornerTransport.collapseImmediate();
        }
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        applyScreenState(visibility == VISIBLE);
    }

    @Override
    public void onScreenStateChanged(int screenState) {
        super.onScreenStateChanged(screenState);
        applyScreenState(screenState == SCREEN_STATE_ON);
    }

    /**
     * Single entry point for every screen-state source ({@code setScreenOn}, window visibility,
     * panel power). {@code settings.aod} is only true while the panel is off, so a flip has to
     * invalidate the cached settings JSON and push one frame <em>before</em> {@code power()} stops
     * or restarts the RAF loop; otherwise a lit screen keeps rendering the degraded AOD motion.
     */
    private void applyScreenState(boolean on) {
        boolean changed = screenOn != on;
        screenOn = on;
        if (!active) {
            return;
        }
        if (changed) {
            settingsJson = "{}";
            pushFrame();
        }
        FoliaRender.power(webView, on);
        syncTicker(lastPlaying);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0 && (w != oldw || h != oldh)) {
            WebView view = webView;
            if (view != null) {
                try {
                    view.evaluateJavascript("window.FoliaViewport&&window.FoliaViewport.resize("
                            + w + "," + h + ")", null);
                } catch (Throwable t) {
                    Log.w(TAG, "viewport resize failed: " + t);
                }
            }
            // Force buildSettingsJson() to run again so readingBox() picks up the new cutout.
            settingsJson = "{}";
            pushFrame();
        }
    }

    // ---------------------------------------------------------------- settings

    private void reloadSettings() {
        boolean wasAutoHide = settings.autoHideControls;
        try {
            Bundle bundle = getContext().getContentResolver()
                    .call(SettingsProvider.URI, SettingsProvider.METHOD_GET, null, null);
            settings = RearSettings.fromBundle(bundle);
        } catch (Throwable t) {
            Log.w(TAG, "settings unavailable, using defaults: " + t);
            settings = RearSettings.defaults();
        }
        if (wasAutoHide != settings.autoHideControls) {
            controlsRevealed = settings.showNativeControls && !effectiveAod();
        }
        // Invalidates buildSettingsJson() so tunings / reducedMotion apply on the next frame.
        settingsJson = "{}";
        trackKey = "";
        updateControlsVisibility();
        if (active && screenOn) {
            FoliaRender.power(webView, true);
        }
        pushFrame();
    }

    private void registerSettingsObserver() {
        if (settingsObserver != null) {
            return;
        }
        settingsObserver = new ContentObserver(main) {
            @Override
            public void onChange(boolean selfChange) {
                reloadSettings();
            }
        };
        try {
            getContext().getContentResolver().registerContentObserver(
                    SettingsProvider.URI, false, settingsObserver);
        } catch (Throwable t) {
            Log.w(TAG, "settings observer unavailable: " + t);
        }
    }

    private void unregisterSettingsObserver() {
        if (settingsObserver == null) {
            return;
        }
        try {
            getContext().getContentResolver().unregisterContentObserver(settingsObserver);
        } catch (Throwable ignored) {
            // Process teardown already dropped it.
        }
        settingsObserver = null;
    }

    // ---------------------------------------------------------------- media callback

    private void syncControllerCallback() {
        MediaController desired = active ? controller : null;
        if (desired == callbackController) {
            return;
        }
        unregisterControllerCallback();
        callbackController = desired;
        if (desired != null) {
            try {
                desired.registerCallback(controllerCallback);
            } catch (Throwable t) {
                Log.w(TAG, "register media callback failed: " + t);
                callbackController = null;
            }
        }
    }

    private void unregisterControllerCallback() {
        MediaController current = callbackController;
        callbackController = null;
        if (current != null) {
            try {
                current.unregisterCallback(controllerCallback);
            } catch (Throwable ignored) {
                // Session is already gone.
            }
        }
    }

    /** Media session events arrive on a binder thread; marshal to main for WebView + ticker. */
    private void onMediaEvent() {
        main.post(() -> {
            if (active) {
                pushFrame();
            }
        });
    }

    // ---------------------------------------------------------------- controls

    private void buildControls(Context context) {
        // All icons must come from this module's APK: the host's R.drawable table is unrelated.
        Drawable previousIcon = moduleDrawable(R.drawable.ic_skip_previous);
        Drawable playIcon = moduleDrawable(R.drawable.ic_play_arrow);
        Drawable pauseIcon = moduleDrawable(R.drawable.ic_pause);
        Drawable nextIcon = moduleDrawable(R.drawable.ic_skip_next);

        cornerTransport = new CornerTransportView(context, 48f, 24f, 40f, 20f,
                playIcon, pauseIcon, previousIcon, nextIcon);
        cornerTransport.setVisibility(GONE);
        cornerTransport.setAlpha(0f);
        LayoutParams params = new LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.END);
        params.rightMargin = dp(18);
        params.bottomMargin = dp(16);
        cornerTransport.setLayoutParams(params);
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
    }

    /** Never let the engine paint its own control glass; the native UI owns all controls. */
    private void suppressEngineControls() {
        FoliaRender.controls(webView, "{\"visible\":false}");
    }

    private void updateControlsVisibility() {
        boolean allowed = active && settings.showNativeControls && !effectiveAod();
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
        if (controlsShown != visible) {
            Log.i(TAG, "controls visible=" + visible);
        }
        controlsShown = visible;
        suppressEngineControls();
        if (cornerTransport == null) {
            return;
        }
        main.removeCallbacks(hideControlsRunnable);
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
                            if (!controlsShown) {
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
        if (active && controlsRevealed && settings.showNativeControls
                && settings.autoHideControls && !effectiveAod()) {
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

    private void transport(String action) {
        MediaController current = controller;
        if (current == null) {
            return;
        }
        try {
            MediaController.TransportControls controls = current.getTransportControls();
            if (controls == null) {
                return;
            }
            switch (action) {
                case "previous":
                    controls.skipToPrevious();
                    break;
                case "next":
                    controls.skipToNext();
                    break;
                case "play":
                    controls.play();
                    break;
                case "pause":
                    controls.pause();
                    break;
                default:
                    PlaybackState state = current.getPlaybackState();
                    if (state != null && state.getState() == PlaybackState.STATE_PLAYING) {
                        controls.pause();
                    } else {
                        controls.play();
                    }
                    break;
            }
            main.postDelayed(this::pushFrame, 150L);
        } catch (Throwable t) {
            Log.w(TAG, "transport " + action + " failed: " + t);
        }
    }

    // ---------------------------------------------------------------- touch

    /**
     * Observes only short blank-area taps; never intercepts moves, never cancels children and never
     * calls requestDisallowInterceptTouchEvent, so the back-screen's native double-tap and swipe
     * gestures keep working untouched.
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            touchActive = true;
            tapDownOutside = !insideTransport(event);
        } else if (action == MotionEvent.ACTION_MOVE && touchActive && tapDownOutside) {
            if (Math.abs(event.getX() - downX) > touchSlop
                    || Math.abs(event.getY() - downY) > touchSlop) {
                tapDownOutside = false;
            }
        } else if (action == MotionEvent.ACTION_UP) {
            boolean tap = touchActive && tapDownOutside && !insideTransport(event);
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

    /**
     * Consumes blank-area DOWN only when a short tap can change the controls' state. The default
     * always-on button needs no blank-tap handling, so the whole blank area stays zero-intervention
     * for the back-screen's native gestures.
     */
    private boolean needsBlankTap() {
        CornerTransportView view = cornerTransport;
        return (view != null && view.isExpanded())
                || (active && settings.showNativeControls && !effectiveAod()
                && settings.autoHideControls);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return needsBlankTap();
    }

    private boolean insideTransport(MotionEvent event) {
        CornerTransportView view = cornerTransport;
        if (view == null || view.getVisibility() != VISIBLE || view.getAlpha() < 0.5f) {
            return false;
        }
        return view.hitTest(event.getX() - view.getLeft(), event.getY() - view.getTop());
    }

    private void handleBlankTap() {
        CornerTransportView view = cornerTransport;
        if (view != null && view.isExpanded()) {
            view.setExpanded(false, true);
            return;
        }
        if (!active || !settings.showNativeControls || effectiveAod()
                || !settings.autoHideControls) {
            return;
        }
        // No delay: the native double-tap-to-sleep belongs to the system, so a single tap reacts
        // immediately without waiting out a double-tap window.
        controlsRevealed = !controlsRevealed;
        if (controlsRevealed) {
            showControls(true, true);
            scheduleAutoHide();
        } else {
            showControls(false, true);
        }
    }

    // ---------------------------------------------------------------- web view

    private void createWebView(Context context) {
        WebView view = new PassThroughWebView(context);
        view.setBackgroundColor(Color.TRANSPARENT);
        view.setClickable(false);
        view.setFocusable(false);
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
        // index.html declares a <meta viewport> in physical panel pixels, so the WebView must
        // honour the wide viewport; otherwise it re-lays the page out at CSS density and the
        // engine's 976 px board gets scaled.
        webSettings.setUseWideViewPort(true);
        webSettings.setSupportMultipleWindows(false);

        // Never promote the WebView into a hardware layer: the overlay is a full-panel surface
        // already and a layer would be rescaled on top of the engine's own pixel math.
        view.setLayerType(View.LAYER_TYPE_NONE, null);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            view.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
        }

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
        engineReady = false;
        frameLogged = false;
        LayoutParams params = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        addView(view, 0, params);
        view.loadUrl(START_URL);
    }

    /** Blank-area pointer stream flows to the system's back-screen gesture recogniser. */
    private static final class PassThroughWebView extends WebView {
        PassThroughWebView(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            return false;
        }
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
            engineReady = false;
            frameLogged = false;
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
        byte[] data = readAsset("assets/engine" + path);
        String mime = mimeType(path);
        if (data == null) {
            Log.w(TAG, "asset missing: " + path);
            return new WebResourceResponse("text/plain", "UTF-8",
                    new ByteArrayInputStream(new byte[0]));
        }
        return new WebResourceResponse(mime, "UTF-8", new ByteArrayInputStream(data));
    }

    private byte[] readAsset(String entryName) {
        synchronized (zipLock) {
            try {
                ZipFile zip = apkZip();
                if (zip == null) {
                    return null;
                }
                ZipEntry entry = zip.getEntry(entryName);
                if (entry == null) {
                    return null;
                }
                try (InputStream in = zip.getInputStream(entry)) {
                    return readAll(in);
                }
            } catch (Throwable t) {
                Log.w(TAG, "asset read failed " + entryName + ": " + t);
                return null;
            }
        }
    }

    /** Keeps one open ZipFile for the module APK; reopening it per asset request is expensive. */
    private ZipFile apkZip() throws Exception {
        ZipFile zip = cachedApk;
        if (zip != null) {
            return zip;
        }
        if (apkPath == null) {
            Context module = moduleContext();
            if (module == null) {
                return null;
            }
            ApplicationInfo info = module.getApplicationInfo();
            apkPath = info.sourceDir;
        }
        zip = new ZipFile(apkPath);
        cachedApk = zip;
        return zip;
    }

    private Context resolveModuleContext(Context context) {
        try {
            return context.createPackageContext(MODULE_PKG, Context.CONTEXT_IGNORE_SECURITY);
        } catch (Throwable t) {
            Log.w(TAG, "module context unavailable: " + t);
            return null;
        }
    }

    private Context moduleContext() {
        if (moduleContext == null) {
            moduleContext = resolveModuleContext(getContext());
        }
        return moduleContext;
    }

    /**
     * The overlay runs in the host process ({@code com.xiaomi.subscreencenter}), whose R.drawable
     * IDs are unrelated to this module's. Icons must always be inflated from the module Context.
     */
    private Drawable moduleDrawable(int resId) {
        Context module = moduleContext();
        if (module == null) {
            return null;
        }
        try {
            return module.getDrawable(resId);
        } catch (Throwable t) {
            Log.w(TAG, "module drawable unavailable: " + resId + " " + t);
            return null;
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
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

    /** Re-arms the ticker so an AOD flip takes effect without waiting out the old cadence. */
    private void restartTicker() {
        if (!ticking) {
            return;
        }
        main.removeCallbacks(tick);
        main.post(tick);
    }

    private long tickDelay() {
        return effectiveAod() ? TICK_AOD_MS : TICK_MS;
    }

    private void syncTicker(boolean playing) {
        if (active && screenOn && playing) {
            startTicker();
        } else {
            stopTicker();
        }
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!ticking) {
                return;
            }
            pushFrame();
            // pushFrame() may have stopped the ticker on a paused frame.
            if (ticking) {
                main.postDelayed(this, tickDelay());
            }
        }
    };

    private void pushFrame() {
        WebView view = webView;
        MediaController current = controller;
        if (!active || view == null || !engineBooted || current == null) {
            stopTicker();
            return;
        }
        boolean playing = false;
        try {
            long now = System.currentTimeMillis();
            PlaybackState state = current.getPlaybackState();
            MediaMetadata metadata = current.getMetadata();

            double position = 0;
            float speed = 1f;
            if (state != null) {
                position = state.getPosition() / 1000.0;
                playing = state.getState() == PlaybackState.STATE_PLAYING;
                speed = state.getPlaybackSpeed() > 0 ? state.getPlaybackSpeed() : 1f;
                if (playing) {
                    long elapsed = SystemClock.elapsedRealtime() - state.getLastPositionUpdateTime();
                    if (elapsed > 0) {
                        position += elapsed / 1000.0 * speed;
                    }
                }
            }

            String lyricInfo = null;
            String title = "";
            String artist = "";
            String mediaId = "";
            if (metadata != null) {
                // The platform copies Ciko's extras onto the metadata itself; the description
                // extras path is only a fallback because getString() throws on unknown keys.
                lyricInfo = metadataString(metadata, LYRIC_INFO_KEY);
                if (lyricInfo == null || lyricInfo.isEmpty()) {
                    Bundle extras = metadata.getDescription() == null
                            ? null : metadata.getDescription().getExtras();
                    lyricInfo = extras == null ? null : extras.getString(LYRIC_INFO_KEY);
                }
                title = stringOf(metadata, MediaMetadata.METADATA_KEY_TITLE);
                artist = stringOf(metadata, MediaMetadata.METADATA_KEY_ARTIST);
                mediaId = stringOf(metadata, MediaMetadata.METADATA_KEY_MEDIA_ID);
            }

            // The ticker runs every 100 ms; re-parsing the whole word-by-word LRC and re-encoding
            // the cover on each tick is wasted work. Only rebuild the track when it actually
            // changes: same media id, title, artist, translation mode and lyric payload.
            String key = mediaId + "|" + title + "|" + artist + "|" + settings.showTranslation + "|"
                    + (lyricInfo == null ? 0 : lyricInfo.length()) + ":"
                    + (lyricInfo == null ? 0 : lyricInfo.hashCode());
            boolean trackChanged = !key.equals(trackKey);
            if (trackChanged) {
                LyricInfoParser.Result parsed =
                        LyricInfoParser.parse(lyricInfo, settings.showTranslation);
                songId = !parsed.songId.isEmpty() ? parsed.songId : mediaId;
                parsedLineCount = parsed.lines.size();
                String cover = coverFor(metadata, songId);
                trackJson = LyricInfoParser.toTrackJson(parsed, cover, title, artist, mediaId)
                        .toString();
                trackKey = key;
            }
            if (settingsJson.equals("{}")) {
                settingsJson = buildSettingsJson().toString();
            }

            if (!songId.equals(lastPushedSongId)
                    || playing != lastPlaying
                    || Math.abs(position - lastPushedPosition) > 0.75) {
                clockRevision++;
            }
            lastPushedSongId = songId;
            lastPlaying = playing;

            String payload = "{\"revision\":" + (++revision)
                    + ",\"playing\":" + playing
                    + ",\"position\":" + number(position)
                    + ",\"speed\":" + number(speed)
                    + ",\"sentAt\":" + now
                    + ",\"clockRevision\":" + clockRevision
                    + ",\"connected\":true"
                    + ",\"demo\":false"
                    + ",\"track\":" + trackJson
                    + ",\"settings\":" + settingsJson
                    + "}";
            FoliaRender.accept(view, payload);
            lastPushedPosition = position;

            if (!frameLogged || trackChanged) {
                frameLogged = true;
                Log.i(TAG, "pushed track=" + songId + " lines=" + parsedLineCount
                        + " style=" + settings.style + " playing=" + playing);
            }

            if (cornerTransport != null) {
                cornerTransport.setPlaying(playing);
                long duration = metadata == null
                        ? 0 : metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
                cornerTransport.setProgress(duration > 0
                        ? (float) (Math.min(position, duration) / duration) : -1f);
            }
        } catch (Throwable t) {
            Log.w(TAG, "frame push failed: " + t);
        } finally {
            // Paused frames stop the ticker after the last WebView push, so idle playback never
            // crosses into the engine every 100 ms; the MediaController.Callback restarts it.
            syncTicker(playing);
        }
    }

    private JSONObject buildSettingsJson() {
        JSONObject json = new JSONObject();
        boolean aod = effectiveAod();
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
        float left = safeLeftRatio();
        try {
            box.put("left", (double) left);
            box.put("top", 0.0);
            box.put("right", 1.0);
            box.put("bottom", 1.0);
        } catch (Throwable ignored) {
            // Primitive values only.
        }
        return box;
    }

    /** Normalised left edge of the display cutout, falling back to the measured Xiaomi value. */
    private float safeLeftRatio() {
        float left = DEFAULT_SAFE_LEFT;
        try {
            WindowInsets insets = getRootWindowInsets();
            DisplayCutout cutout = insets == null ? null : insets.getDisplayCutout();
            int width = getWidth();
            if (cutout != null && width > 0) {
                Insets safe = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                        ? insets.getInsets(WindowInsets.Type.displayCutout())
                        : null;
                int safeLeft = safe != null ? safe.left : cutout.getSafeInsetLeft();
                if (safeLeft > 0) {
                    left = Math.min(0.5f, safeLeft / (float) width);
                }
            }
        } catch (Throwable ignored) {
            // Fall back to the measured Xiaomi value.
        }
        return left;
    }

    private String coverFor(MediaMetadata metadata, String id) {
        if (metadata == null || id == null || id.isEmpty()) {
            return null;
        }
        String cached = coverCache.get(id);
        if (cached != null) {
            return cached;
        }
        try {
            Bitmap bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
            if (bitmap == null) {
                bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART);
            }
            if (bitmap == null) {
                bitmap = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
            }
            if (bitmap == null) {
                return null;
            }
            Bitmap scaled = scaleDown(bitmap, 256);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Bitmap.CompressFormat format = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
            scaled.compress(format, 85, out);
            if (scaled != bitmap) {
                scaled.recycle();
            }
            String url = "data:image/webp;base64,"
                    + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            coverCache.put(id, url);
            return url;
        } catch (Throwable t) {
            Log.w(TAG, "cover encode failed: " + t);
            return null;
        }
    }

    private static Bitmap scaleDown(Bitmap source, int maxSize) {
        int width = source.getWidth();
        int height = source.getHeight();
        int largest = Math.max(width, height);
        if (largest <= maxSize) {
            return source;
        }
        float ratio = maxSize / (float) largest;
        return Bitmap.createScaledBitmap(source,
                Math.max(1, Math.round(width * ratio)),
                Math.max(1, Math.round(height * ratio)), true);
    }

    private static String stringOf(MediaMetadata metadata, String key) {
        CharSequence value = metadata.getText(key);
        return value == null ? "" : value.toString();
    }

    private static String metadataString(MediaMetadata metadata, String key) {
        try {
            return metadata.getString(key);
        } catch (Throwable t) {
            // Unknown/non-text keys throw IllegalArgumentException on some platform versions.
            return null;
        }
    }

    private static String number(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "0";
        }
        return Double.toString(value);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------- bridge

    /** Engine -> host callbacks, see ENGINE_PROTOCOL.md §5. */
    public final class FoliaBridge {

        @JavascriptInterface
        public String viewport() {
            int width = 0;
            int height = 0;
            try {
                Display display = getDisplay();
                if (display != null) {
                    Display.Mode mode = display.getMode();
                    width = mode.getPhysicalWidth();
                    height = mode.getPhysicalHeight();
                }
            } catch (Throwable ignored) {
                // Fall through to view/display metrics.
            }
            if (width <= 0 || height <= 0) {
                width = getWidth();
                height = getHeight();
            }
            if (width <= 0 || height <= 0) {
                DisplayMetrics metrics = getResources().getDisplayMetrics();
                width = metrics.widthPixels;
                height = metrics.heightPixels;
            }
            return "{\"width\":" + width + ",\"height\":" + height + "}";
        }

        @JavascriptInterface
        public void boot(String json) {
            Log.i(TAG, "engine boot " + json);
            main.post(() -> {
                engineBooted = true;
                frameLogged = false;
                WebView view = webView;
                if (!active || view == null) {
                    return;
                }
                // The engine only reports ready() after the first accept(), so the first frame has
                // to be pushed from here or boot/ready never resolves and the WebView stays black.
                FoliaRender.power(view, screenOn);
                suppressEngineControls();
                pushFrame();
            });
        }

        @JavascriptInterface
        public void ready(String styles) {
            Log.i(TAG, "engine ready: " + styles);
            main.post(() -> {
                engineReady = true;
                WebView view = webView;
                if (view != null) {
                    view.setBackgroundColor(Color.BLACK);
                    view.animate().alpha(1f).setDuration(200).start();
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
            return "{}";
        }
    }
}
