package com.ck.cikorear.hook;

import android.content.Context;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import com.ck.cikorear.config.HookStatus;
import com.ck.cikorear.config.SettingsProvider;
import com.ck.cikorear.overlay.RearOverlayView;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Takes over the secondary display's music card for Ciko only.
 *
 * <p>Mounting is lazy and retried with a 100 / 400 / 1500 ms backoff because the MAML tree is not
 * ready when {@code onAttachedToWindow} fires. Native drawing is suppressed only while a Ciko
 * session is active and the overlay is attached; every other player keeps the stock card.</p>
 */
public final class MamlRearHook {

    private static final String TAG = "CikoRear";
    private static final String TARGET_PKG = "com.ck.ciko";
    private static final String MAML_VIEW = "com.miui.maml.component.MamlView";
    private static final String SCREEN_ELEMENT_ROOT = "com.miui.maml.ScreenElementRoot";
    private static final String MUSIC_ELEMENT = "com.miui.maml.elements.MusicControlScreenElement";
    /**
     * SubScreenCenter_MamlWidget.E2.i.e(boolean) also writes {@code aod_desk_state} ("1"/"0") and
     * then sends exactly these two commands through {@code MamlView.sendCommand(String)}; the
     * panel stays ON and {@code onPause()} is never called, so this is the only AOD signal.
     */
    private static final String CMD_ENTER_AOD = "enterAod";
    private static final String CMD_EXIT_AOD = "exitAod";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, RearOverlayView> OVERLAYS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, RearOverlayView> ROOTS =
            Collections.synchronizedMap(new WeakHashMap<>());
    /** Last AOD command seen per MamlView, replayed when the overlay mounts late. */
    private static final Map<Object, Boolean> AOD_STATE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<Object> ELEMENTS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private static volatile String activePackage;
    private static volatile MediaController activeController;
    private static boolean sessionWatcherStarted;
    private static boolean pollerStarted;

    private static volatile boolean hookLoaded;
    private static volatile boolean mamlHooked;
    private static volatile boolean overlayMounted;
    private static String lastReportedSignature;

    private MamlRearHook() {
    }

    public static boolean isMamlHooked() {
        return mamlHooked;
    }

    public static boolean isOverlayMounted() {
        return overlayMounted;
    }

    /** Called by the Xposed entry once hook installation has finished. */
    public static void markHookLoaded() {
        hookLoaded = true;
    }

    public static void install(ClassLoader classLoader) {
        hookMamlView(classLoader);
        hookScreenElementRoot(classLoader);
        hookMusicElement(classLoader);
        startPoller();
    }

    // ---------------------------------------------------------------- MamlView

    private static void hookMamlView(ClassLoader classLoader) {
        Class<?> cls = XposedHelpers.findClassIfExists(MAML_VIEW, classLoader);
        if (cls == null) {
            Log.w(TAG, "MamlView not found");
            return;
        }
        int hooked = 0;
        hooked += hookAll(cls, "onAttachedToWindow", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                Object target = param.thisObject;
                if (!(target instanceof View)) {
                    return;
                }
                Context context = ((View) target).getContext();
                ensureSessionWatcher(context);
                reportStatus(context);
                scheduleMount(target, 0);
            }
        });
        hooked += hookAll(cls, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                RearOverlayView overlay = OVERLAYS.get(param.thisObject);
                if (overlay != null) {
                    overlay.setScreenOn(true);
                }
            }
        });
        hooked += hookAll(cls, "onPause", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                RearOverlayView overlay = OVERLAYS.get(param.thisObject);
                if (overlay != null) {
                    overlay.setScreenOn(false);
                }
            }
        });
        hooked += hookAll(cls, "sendCommand", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.args == null || param.args.length == 0
                        || !(param.args[0] instanceof String)) {
                    return;
                }
                onMamlCommand(param.thisObject, (String) param.args[0]);
            }
        });
        hooked += hookAll(cls, "onDestroy", new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                removeOverlay(param.thisObject);
            }
        });
        if (hooked > 0) {
            mamlHooked = true;
        }
    }

    /**
     * Fallback for firmware that reimplements {@code MamlView.sendCommand} without calling it:
     * the MAML root receives the same command string.
     */
    private static void hookScreenElementRoot(ClassLoader classLoader) {
        Class<?> cls = XposedHelpers.findClassIfExists(SCREEN_ELEMENT_ROOT, classLoader);
        if (cls == null) {
            Log.w(TAG, "ScreenElementRoot not found");
            return;
        }
        hookAll(cls, "onCommand", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                if (param.args == null || param.args.length == 0
                        || !(param.args[0] instanceof String)) {
                    return;
                }
                RearOverlayView overlay;
                synchronized (ROOTS) {
                    overlay = ROOTS.get(param.thisObject);
                }
                if (overlay == null) {
                    return;
                }
                // Silent: on this firmware MamlView#sendCommand already logged the same command,
                // and this hook exists only for builds that dispatch without going through it.
                onAodCommand(overlay, (String) param.args[0], false);
            }
        });
    }

    private static void onMamlCommand(Object mamlView, String cmd) {
        boolean inAod;
        if (CMD_ENTER_AOD.equals(cmd)) {
            inAod = true;
        } else if (CMD_EXIT_AOD.equals(cmd)) {
            inAod = false;
        } else {
            return;
        }
        AOD_STATE.put(mamlView, inAod);
        RearOverlayView overlay = OVERLAYS.get(mamlView);
        if (overlay != null) {
            onAodCommand(overlay, cmd, true);
        }
    }

    private static void onAodCommand(RearOverlayView overlay, String cmd, boolean log) {
        if (!CMD_ENTER_AOD.equals(cmd) && !CMD_EXIT_AOD.equals(cmd)) {
            return;
        }
        boolean inAod = CMD_ENTER_AOD.equals(cmd);
        if (log) {
            Log.i(TAG, "system AOD -> " + inAod + " cmd=" + cmd);
        }
        MAIN.post(() -> overlay.setInAod(inAod));
    }

    private static void scheduleMount(Object mamlView, int attempt) {
        long delay = attempt == 0 ? 100L : attempt == 1 ? 400L : 1500L;
        MAIN.postDelayed(() -> {
            boolean done;
            try {
                done = tryMount(mamlView);
            } catch (Throwable t) {
                Log.w(TAG, "mount attempt " + attempt + " failed: " + t);
                done = false;
            }
            if (!done && attempt < 2) {
                scheduleMount(mamlView, attempt + 1);
            } else if (!done) {
                Log.w(TAG, "MAML tree still not ready; overlay not mounted");
            }
        }, delay);
    }

    /**
     * @return true when the card is either mounted or genuinely not ours (main display, missing
     *         music element), false when the tree is simply not ready yet.
     */
    private static boolean tryMount(Object mamlView) {
        if (!(mamlView instanceof View)) {
            return true;
        }
        View view = (View) mamlView;
        if (view.getDisplay() == null || view.getDisplay().getDisplayId() == 0) {
            return true;
        }
        Object root = field(mamlView, "mRoot");
        if (root == null) {
            return false;
        }
        Object element = findElement(root);
        if (!isMusicElement(element)) {
            return false;
        }
        // Some firmware builds hand back a MamlViewManager that is not a ViewGroup; the MAML view
        // itself always is one, so fall back to it instead of failing the whole mount.
        Object viewManager = call(root, "getViewManager");
        ViewGroup container;
        if (viewManager instanceof ViewGroup) {
            container = (ViewGroup) viewManager;
        } else if (view instanceof ViewGroup) {
            container = (ViewGroup) view;
        } else {
            return false;
        }
        if (container.findViewWithTag(RearOverlayView.TAG) != null) {
            return true;
        }
        Context context = view.getContext();
        if (context == null) {
            return false;
        }
        RearOverlayView overlay = new RearOverlayView(context);
        container.addView(overlay, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        OVERLAYS.put(mamlView, overlay);
        ROOTS.put(root, overlay);
        ELEMENTS.add(element);
        Boolean knownAod = AOD_STATE.get(mamlView);
        if (knownAod != null && knownAod) {
            overlay.setInAod(true);
        }
        overlayMounted = true;
        Log.i(TAG, "overlay mounted on display " + view.getDisplay().getDisplayId());
        applyActive(activePackage, activeController);
        reportStatus(context);
        return true;
    }

    private static void removeOverlay(Object mamlView) {
        RearOverlayView overlay = OVERLAYS.remove(mamlView);
        AOD_STATE.remove(mamlView);
        if (overlay == null) {
            return;
        }
        synchronized (ROOTS) {
            ROOTS.values().remove(overlay);
        }
        ViewGroup parent = (ViewGroup) overlay.getParent();
        if (parent != null) {
            parent.removeView(overlay);
        }
        overlay.release();
        overlayMounted = !OVERLAYS.isEmpty();
        Log.i(TAG, "overlay released");
        reportStatus(overlay.getContext());
    }

    // ---------------------------------------------------------------- music element

    private static void hookMusicElement(ClassLoader classLoader) {
        Class<?> cls = XposedHelpers.findClassIfExists(MUSIC_ELEMENT, classLoader);
        if (cls == null) {
            Log.w(TAG, "MusicControlScreenElement not found");
            return;
        }
        XC_MethodHook suppress = new XC_MethodHook() {
            @Override
            protected void beforeHookedMethod(MethodHookParam param) {
                if (shouldSuppress()) {
                    param.setResult(null);
                }
            }
        };
        int hooked = 0;
        hooked += hookAll(cls, "handleArtwork", suppress);
        hooked += hookAll(cls, "handleLyric", suppress);
        hooked += hookAll(cls, "handleProgress", suppress);
        hooked += hookAll(cls, "startProgressUpdate", suppress);
        if (hooked > 0) {
            mamlHooked = true;
        }
    }

    private static boolean shouldSuppress() {
        if (!TARGET_PKG.equals(activePackage)) {
            return false;
        }
        synchronized (OVERLAYS) {
            for (RearOverlayView overlay : OVERLAYS.values()) {
                if (overlay.isActive()) {
                    return true;
                }
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- sessions

    private static void ensureSessionWatcher(Context context) {
        if (sessionWatcherStarted || context == null) {
            return;
        }
        sessionWatcherStarted = true;
        try {
            MediaSessionManager manager =
                    (MediaSessionManager) context.getSystemService(Context.MEDIA_SESSION_SERVICE);
            if (manager == null) {
                Log.w(TAG, "MediaSessionManager unavailable; falling back to field polling");
                return;
            }
            manager.addOnActiveSessionsChangedListener(
                    controllers -> MAIN.post(() -> onSessions(controllers)), null);
            onSessions(manager.getActiveSessions(null));
            Log.i(TAG, "media session listener attached");
        } catch (Throwable t) {
            // Without notification-listener access the framework throws SecurityException; the
            // poller below still mirrors MusicControlScreenElement.mMusicController.
            Log.w(TAG, "session listener unavailable: " + t);
        }
    }

    private static void onSessions(List<MediaController> controllers) {
        if (controllers == null || controllers.isEmpty()) {
            applyActive(null, null);
            return;
        }
        MediaController chosen = null;
        for (MediaController controller : controllers) {
            if (TARGET_PKG.equals(controller.getPackageName())) {
                chosen = controller;
                break;
            }
        }
        if (chosen == null) {
            for (MediaController controller : controllers) {
                if (isPlaying(controller)) {
                    chosen = controller;
                    break;
                }
            }
        }
        if (chosen == null) {
            chosen = controllers.get(0);
        }
        applyActive(chosen.getPackageName(), chosen);
    }

    private static void startPoller() {
        if (pollerStarted) {
            return;
        }
        pollerStarted = true;
        MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    MediaController fromCard = controllerFromElements();
                    if (fromCard != null) {
                        applyActive(fromCard.getPackageName(), fromCard);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "session poll failed: " + t);
                }
                MAIN.postDelayed(this, 1000L);
            }
        }, 1000L);
    }

    private static void applyActive(String pkg, MediaController controller) {
        activePackage = pkg;
        activeController = controller;
        synchronized (OVERLAYS) {
            for (RearOverlayView overlay : OVERLAYS.values()) {
                overlay.setActive(pkg, controller);
            }
        }
    }

    private static MediaController controllerFromElements() {
        List<Object> snapshot;
        synchronized (ELEMENTS) {
            snapshot = new ArrayList<>(ELEMENTS);
        }
        for (Object element : snapshot) {
            Object value = field(element, "mMusicController");
            if (value instanceof MediaController) {
                return (MediaController) value;
            }
            if (value == null) {
                continue;
            }
            // MusicControlScreenElement#mMusicController is com.miui.maml.elements.MusicController,
            // not android.media.session.MediaController. It wraps the platform controller and
            // exposes it either through a field or a getter depending on the firmware.
            Object wrapped = field(value, "mMediaController");
            if (wrapped instanceof MediaController) {
                return (MediaController) wrapped;
            }
            Object viaGetter = call(value, "getMediaController");
            if (viaGetter instanceof MediaController) {
                return (MediaController) viaGetter;
            }
        }
        return null;
    }

    private static boolean isPlaying(MediaController controller) {
        try {
            PlaybackState state = controller.getPlaybackState();
            return state != null && state.getState() == PlaybackState.STATE_PLAYING;
        } catch (Throwable t) {
            return false;
        }
    }

    // ---------------------------------------------------------------- diagnostics

    /** Reports the current hook state only when it changed, off the caller's thread. */
    private static synchronized void reportStatus(Context context) {
        if (context == null) {
            return;
        }
        String lastError = WhitelistHook.getLastError();
        String signature = hookLoaded + "|" + WhitelistHook.isWhitelistHooked() + "|"
                + WhitelistHook.isMappingHooked() + "|" + WhitelistHook.getMappingClassName() + "|"
                + mamlHooked + "|" + overlayMounted + "|" + lastError;
        if (signature.equals(lastReportedSignature)) {
            return;
        }
        lastReportedSignature = signature;
        Context application = context.getApplicationContext();
        final Context reportContext = application != null ? application : context;
        HookStatus status = new HookStatus(hookLoaded, WhitelistHook.isWhitelistHooked(),
                WhitelistHook.isMappingHooked(), WhitelistHook.getMappingClassName(),
                mamlHooked, overlayMounted, lastError, 0L);
        final Bundle extras = status.toBundle();
        Thread reporter = new Thread(() -> {
            try {
                reportContext.getContentResolver().call(
                        SettingsProvider.URI, SettingsProvider.METHOD_REPORT_STATUS, null, extras);
            } catch (Throwable t) {
                Log.w(TAG, "status report failed: " + t);
            }
        }, "CikoRearStatus");
        reporter.setDaemon(true);
        reporter.start();
    }

    // ---------------------------------------------------------------- reflection

    private static Object findElement(Object root) {
        return call(root, "findElement", "music_control");
    }

    private static boolean isMusicElement(Object element) {
        if (element == null) {
            return false;
        }
        Class<?> cursor = element.getClass();
        while (cursor != null) {
            if (MUSIC_ELEMENT.equals(cursor.getName())) {
                return true;
            }
            cursor = cursor.getSuperclass();
        }
        return false;
    }

    private static Object field(Object target, String name) {
        if (target == null) {
            return null;
        }
        try {
            return XposedHelpers.getObjectField(target, name);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object call(Object target, String name, Object... args) {
        if (target == null) {
            return null;
        }
        try {
            return XposedHelpers.callMethod(target, name, args);
        } catch (Throwable t) {
            return null;
        }
    }

    private static int hookAll(Class<?> cls, String name, XC_MethodHook hook) {
        int hooked = 0;
        for (Method method : methodsOf(cls)) {
            if (!method.getName().equals(name)) {
                continue;
            }
            try {
                XposedBridge.hookMethod(method, hook);
                hooked++;
            } catch (Throwable t) {
                Log.w(TAG, "hook " + name + " failed: " + t);
            }
        }
        if (hooked == 0) {
            Log.w(TAG, "method not found: " + cls.getName() + "#" + name);
        } else {
            Log.i(TAG, "hooked " + cls.getSimpleName() + "#" + name);
        }
        return hooked;
    }

    private static List<Method> methodsOf(Class<?> cls) {
        List<Method> methods = new ArrayList<>();
        Class<?> cursor = cls;
        while (cursor != null && cursor != Object.class) {
            // Never walk into the framework: hooking android.view.View#onAttachedToWindow would
            // fire for every view in the host process, not just the MAML card.
            if (isFramework(cursor)) {
                break;
            }
            try {
                Collections.addAll(methods, cursor.getDeclaredMethods());
            } catch (Throwable ignored) {
                // Keep walking the hierarchy.
            }
            cursor = cursor.getSuperclass();
        }
        return methods;
    }

    private static boolean isFramework(Class<?> cls) {
        String name = cls.getName();
        return name.startsWith("android.") || name.startsWith("androidx.")
                || name.startsWith("java.") || name.startsWith("kotlin.");
    }
}
