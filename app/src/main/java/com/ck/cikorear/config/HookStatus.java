package com.ck.cikorear.config;

import android.os.Bundle;

import org.json.JSONObject;

/**
 * Immutable snapshot of the runtime Xposed hook state, reported by {@code subscreencenter} back to
 * the settings provider so the settings page can show which hook layers actually took effect.
 */
public final class HookStatus {

    public static final String KEY_HOOK_LOADED = "hookLoaded";
    public static final String KEY_WHITELIST_HOOKED = "whitelistHooked";
    public static final String KEY_MAPPING_HOOKED = "mappingHooked";
    public static final String KEY_MAPPING_CLASS_NAME = "mappingClassName";
    public static final String KEY_MAML_HOOKED = "mamlHooked";
    public static final String KEY_OVERLAY_MOUNTED = "overlayMounted";
    public static final String KEY_LAST_ERROR = "lastError";
    public static final String KEY_UPDATED_AT_MS = "updatedAtMs";

    public final boolean hookLoaded;
    public final boolean whitelistHooked;
    public final boolean mappingHooked;
    public final String mappingClassName;
    public final boolean mamlHooked;
    public final boolean overlayMounted;
    public final String lastError;
    public final long updatedAtMs;

    public HookStatus(boolean hookLoaded, boolean whitelistHooked, boolean mappingHooked,
                      String mappingClassName, boolean mamlHooked, boolean overlayMounted,
                      String lastError, long updatedAtMs) {
        this.hookLoaded = hookLoaded;
        this.whitelistHooked = whitelistHooked;
        this.mappingHooked = mappingHooked;
        this.mappingClassName = mappingClassName == null ? "" : mappingClassName;
        this.mamlHooked = mamlHooked;
        this.overlayMounted = overlayMounted;
        this.lastError = lastError == null ? "" : lastError;
        this.updatedAtMs = Math.max(0L, updatedAtMs);
    }

    public static HookStatus empty() {
        return new HookStatus(false, false, false, "", false, false, "", 0L);
    }

    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putBoolean(KEY_HOOK_LOADED, hookLoaded);
        bundle.putBoolean(KEY_WHITELIST_HOOKED, whitelistHooked);
        bundle.putBoolean(KEY_MAPPING_HOOKED, mappingHooked);
        bundle.putString(KEY_MAPPING_CLASS_NAME, mappingClassName);
        bundle.putBoolean(KEY_MAML_HOOKED, mamlHooked);
        bundle.putBoolean(KEY_OVERLAY_MOUNTED, overlayMounted);
        bundle.putString(KEY_LAST_ERROR, lastError);
        bundle.putLong(KEY_UPDATED_AT_MS, updatedAtMs);
        return bundle;
    }

    public static HookStatus fromBundle(Bundle bundle) {
        if (bundle == null) {
            return empty();
        }
        return new HookStatus(
                bundle.getBoolean(KEY_HOOK_LOADED, false),
                bundle.getBoolean(KEY_WHITELIST_HOOKED, false),
                bundle.getBoolean(KEY_MAPPING_HOOKED, false),
                bundle.getString(KEY_MAPPING_CLASS_NAME, ""),
                bundle.getBoolean(KEY_MAML_HOOKED, false),
                bundle.getBoolean(KEY_OVERLAY_MOUNTED, false),
                bundle.getString(KEY_LAST_ERROR, ""),
                bundle.getLong(KEY_UPDATED_AT_MS, 0L));
    }

    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        try {
            json.put(KEY_HOOK_LOADED, hookLoaded);
            json.put(KEY_WHITELIST_HOOKED, whitelistHooked);
            json.put(KEY_MAPPING_HOOKED, mappingHooked);
            json.put(KEY_MAPPING_CLASS_NAME, mappingClassName);
            json.put(KEY_MAML_HOOKED, mamlHooked);
            json.put(KEY_OVERLAY_MOUNTED, overlayMounted);
            json.put(KEY_LAST_ERROR, lastError);
            json.put(KEY_UPDATED_AT_MS, updatedAtMs);
        } catch (Throwable ignored) {
            // Only primitive values are written here.
        }
        return json;
    }

    public static HookStatus fromJson(JSONObject json) {
        if (json == null) {
            return empty();
        }
        return new HookStatus(
                json.optBoolean(KEY_HOOK_LOADED, false),
                json.optBoolean(KEY_WHITELIST_HOOKED, false),
                json.optBoolean(KEY_MAPPING_HOOKED, false),
                json.optString(KEY_MAPPING_CLASS_NAME, ""),
                json.optBoolean(KEY_MAML_HOOKED, false),
                json.optBoolean(KEY_OVERLAY_MOUNTED, false),
                json.optString(KEY_LAST_ERROR, ""),
                json.optLong(KEY_UPDATED_AT_MS, 0L));
    }

    /** Merges only the diagnostic keys present in {@code extras}, refreshing the timestamp. */
    public HookStatus merge(Bundle extras) {
        return merge(bundleToJson(extras), System.currentTimeMillis());
    }

    /** Merges only the diagnostic keys present in {@code patch}, refreshing the timestamp. */
    public HookStatus merge(JSONObject patch) {
        return merge(patch, System.currentTimeMillis());
    }

    /** Deterministic merge used for persistence and tests. */
    public HookStatus merge(JSONObject patch, long nowMs) {
        if (patch == null) {
            return new HookStatus(hookLoaded, whitelistHooked, mappingHooked, mappingClassName,
                    mamlHooked, overlayMounted, lastError, Math.max(0L, nowMs));
        }
        return new HookStatus(
                patch.has(KEY_HOOK_LOADED) ? patch.optBoolean(KEY_HOOK_LOADED, hookLoaded) : hookLoaded,
                patch.has(KEY_WHITELIST_HOOKED)
                        ? patch.optBoolean(KEY_WHITELIST_HOOKED, whitelistHooked) : whitelistHooked,
                patch.has(KEY_MAPPING_HOOKED)
                        ? patch.optBoolean(KEY_MAPPING_HOOKED, mappingHooked) : mappingHooked,
                patch.has(KEY_MAPPING_CLASS_NAME)
                        ? patch.optString(KEY_MAPPING_CLASS_NAME, mappingClassName) : mappingClassName,
                patch.has(KEY_MAML_HOOKED) ? patch.optBoolean(KEY_MAML_HOOKED, mamlHooked) : mamlHooked,
                patch.has(KEY_OVERLAY_MOUNTED)
                        ? patch.optBoolean(KEY_OVERLAY_MOUNTED, overlayMounted) : overlayMounted,
                patch.has(KEY_LAST_ERROR) ? patch.optString(KEY_LAST_ERROR, lastError) : lastError,
                Math.max(0L, nowMs));
    }

    private static JSONObject bundleToJson(Bundle extras) {
        JSONObject patch = new JSONObject();
        if (extras == null) {
            return patch;
        }
        try {
            if (extras.containsKey(KEY_HOOK_LOADED)) {
                patch.put(KEY_HOOK_LOADED, extras.getBoolean(KEY_HOOK_LOADED));
            }
            if (extras.containsKey(KEY_WHITELIST_HOOKED)) {
                patch.put(KEY_WHITELIST_HOOKED, extras.getBoolean(KEY_WHITELIST_HOOKED));
            }
            if (extras.containsKey(KEY_MAPPING_HOOKED)) {
                patch.put(KEY_MAPPING_HOOKED, extras.getBoolean(KEY_MAPPING_HOOKED));
            }
            if (extras.containsKey(KEY_MAPPING_CLASS_NAME)) {
                patch.put(KEY_MAPPING_CLASS_NAME, extras.getString(KEY_MAPPING_CLASS_NAME));
            }
            if (extras.containsKey(KEY_MAML_HOOKED)) {
                patch.put(KEY_MAML_HOOKED, extras.getBoolean(KEY_MAML_HOOKED));
            }
            if (extras.containsKey(KEY_OVERLAY_MOUNTED)) {
                patch.put(KEY_OVERLAY_MOUNTED, extras.getBoolean(KEY_OVERLAY_MOUNTED));
            }
            if (extras.containsKey(KEY_LAST_ERROR)) {
                patch.put(KEY_LAST_ERROR, extras.getString(KEY_LAST_ERROR));
            }
        } catch (Throwable ignored) {
            // A malformed bundle only leaves the corresponding keys unpatched.
        }
        return patch;
    }
}
