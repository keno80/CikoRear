package com.ck.cikorear.overlay;

import android.os.Handler;
import android.os.Looper;
import android.webkit.WebView;

/**
 * Thin wrapper over the engine's {@code window.FoliaRender} surface. Every call is marshalled to
 * the main thread because {@link WebView#evaluateJavascript} is main-thread only.
 */
public final class FoliaRender {

    private FoliaRender() {
    }

    public static void accept(WebView view, String payloadJson) {
        eval(view, "window.FoliaRender&&window.FoliaRender.accept(" + payloadJson + ")");
    }

    public static void power(WebView view, boolean on) {
        eval(view, "window.FoliaRender&&window.FoliaRender.power(" + on + ")");
    }

    public static void controls(WebView view, String geometryJson) {
        eval(view, "window.FoliaRender&&window.FoliaRender.controls(" + geometryJson + ")");
    }

    private static void eval(WebView view, String script) {
        if (view == null) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(() -> eval(view, script));
            return;
        }
        try {
            view.evaluateJavascript(script, null);
        } catch (Throwable ignored) {
            // The WebView can be torn down between frames; the next one recreates it.
        }
    }
}
