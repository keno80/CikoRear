package com.ck.cikorear.config;

import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable rear-screen configuration shared by the settings page, the content provider and the
 * in-process overlay. All values are clamped on construction so a corrupted preference file can
 * never push the Folia engine into NaN territory.
 */
public final class RearSettings {

    public static final String KEY_STYLE = "style";
    public static final String KEY_BACKGROUND = "background";
    public static final String KEY_FPS = "fps";
    public static final String KEY_TEXT_SCALE = "textScale";
    public static final String KEY_OFFSET_MS = "offsetMs";
    public static final String KEY_SHOW_TRANSLATION = "showTranslation";
    public static final String KEY_DOUBLE_TAP_SWITCH = "doubleTapSwitchStyle";
    public static final String KEY_AOD = "aodEnabled";
    public static final String KEY_NATIVE_CONTROLS = "showNativeControls";
    public static final String KEY_REDUCED_MOTION = "reducedMotion";
    public static final String KEY_TUNINGS = "tunings";
    public static final String KEY_CYCLE_STYLES = "cycleStyles";
    public static final String KEY_AUTO_HIDE_CONTROLS = "autoHideControls";

    public static final String DEFAULT_STYLE = "classic";
    public static final String DEFAULT_BACKGROUND = "monet";
    public static final String DEFAULT_TUNINGS_JSON = "{}";

    /** Engine registry order (15 styles, see ENGINE_PROTOCOL.md §2). */
    public static final List<String> STYLES = Collections.unmodifiableList(Arrays.asList(
            "classic", "fume", "partita", "cadenza", "claddagh",
            "diorama", "hanabi", "lumiere", "monet", "nebbia",
            "pendolo", "sonnet", "still", "tempera", "tilt"));

    /** Engine registry order (5 backgrounds, see ENGINE_PROTOCOL.md §3). */
    public static final List<String> BACKGROUNDS = Collections.unmodifiableList(Arrays.asList(
            "common", "monet", "nomand", "latent", "sora"));

    private static final Map<String, String> STYLE_LABELS = new LinkedHashMap<>();
    private static final Map<String, String> BACKGROUND_LABELS = new LinkedHashMap<>();

    static {
        STYLE_LABELS.put("classic", "经典");
        STYLE_LABELS.put("fume", "烟雾");
        STYLE_LABELS.put("partita", "组曲");
        STYLE_LABELS.put("cadenza", "华彩");
        STYLE_LABELS.put("claddagh", "克拉达");
        STYLE_LABELS.put("diorama", "立体景");
        STYLE_LABELS.put("hanabi", "花火");
        STYLE_LABELS.put("lumiere", "光影");
        STYLE_LABELS.put("monet", "印象");
        STYLE_LABELS.put("nebbia", "雾霭");
        STYLE_LABELS.put("pendolo", "摆钟");
        STYLE_LABELS.put("sonnet", "十四行");
        STYLE_LABELS.put("still", "静读");
        STYLE_LABELS.put("tempera", "丹培拉");
        STYLE_LABELS.put("tilt", "倾斜");

        BACKGROUND_LABELS.put("common", "纯色");
        BACKGROUND_LABELS.put("monet", "封面流体");
        BACKGROUND_LABELS.put("nomand", "流动");
        BACKGROUND_LABELS.put("latent", "潜像");
        BACKGROUND_LABELS.put("sora", "天空");
    }

    public final String style;
    public final String background;
    public final int fps;
    public final float textScale;
    public final int offsetMs;
    public final boolean showTranslation;
    public final boolean doubleTapSwitchStyle;
    public final boolean aodEnabled;
    public final boolean showNativeControls;
    public final boolean reducedMotion;
    public final String tuningsJson;
    public final List<String> cycleStyles;
    public final boolean autoHideControls;

    private RearSettings(String style, String background, int fps, float textScale, int offsetMs,
                         boolean showTranslation, boolean doubleTapSwitchStyle, boolean aodEnabled,
                         boolean showNativeControls, boolean reducedMotion, String tuningsJson,
                         List<String> cycleStyles, boolean autoHideControls) {
        this.style = sanitizeStyle(style);
        this.background = sanitizeBackground(background);
        this.fps = fps == 60 ? 60 : 30;
        this.textScale = clampScale(textScale);
        this.offsetMs = clampOffset(offsetMs);
        this.showTranslation = showTranslation;
        this.doubleTapSwitchStyle = doubleTapSwitchStyle;
        this.aodEnabled = aodEnabled;
        this.showNativeControls = showNativeControls;
        this.reducedMotion = reducedMotion;
        this.tuningsJson = sanitizeTuningsJson(tuningsJson);
        this.cycleStyles = sanitizeCycleStyles(cycleStyles);
        this.autoHideControls = autoHideControls;
    }

    public static RearSettings defaults() {
        return new RearSettings(DEFAULT_STYLE, DEFAULT_BACKGROUND, 30, 1.0f, 0,
                true, true, true, true, false, DEFAULT_TUNINGS_JSON,
                Collections.emptyList(), false);
    }

    public RearSettings withStyle(String value) {
        return new RearSettings(value, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withBackground(String value) {
        return new RearSettings(style, value, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withFps(int value) {
        return new RearSettings(style, background, value, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withTextScale(float value) {
        return new RearSettings(style, background, fps, value, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withOffsetMs(int value) {
        return new RearSettings(style, background, fps, textScale, value, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withShowTranslation(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, value,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withDoubleTapSwitchStyle(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                value, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withAodEnabled(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, value, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withShowNativeControls(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, value, reducedMotion, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withReducedMotion(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, value, tuningsJson,
                cycleStyles, autoHideControls);
    }

    public RearSettings withTuningsJson(String value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, value,
                cycleStyles, autoHideControls);
    }

    public RearSettings withCycleStyles(List<String> value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                value, autoHideControls);
    }

    public RearSettings withAutoHideControls(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls, reducedMotion, tuningsJson,
                cycleStyles, value);
    }

    /** Parsed per-style tuning table; never null and always a valid JSONObject. */
    public JSONObject tuningsObject() {
        try {
            return new JSONObject(tuningsJson);
        } catch (Throwable t) {
            return new JSONObject();
        }
    }

    /** Whether the style has a saved tuning object (even an empty one). */
    public boolean hasCustomTuning(String styleId) {
        return STYLES.contains(styleId) && tuningsObject().optJSONObject(styleId) != null;
    }

    /** Full style registry when the cycle pool is empty, otherwise the configured subset. */
    public List<String> effectiveCycleStyles() {
        return cycleStyles.isEmpty() ? STYLES : cycleStyles;
    }

    /** Next style in the effective cycle pool, wrapping around. */
    public String nextStyle() {
        List<String> pool = effectiveCycleStyles();
        int index = pool.indexOf(style);
        return pool.get((index + 1) % pool.size());
    }

    public static String styleLabel(String id) {
        String label = STYLE_LABELS.get(id);
        return label == null ? id : label;
    }

    public static String backgroundLabel(String id) {
        String label = BACKGROUND_LABELS.get(id);
        return label == null ? id : label;
    }

    public Bundle toBundle() {
        Bundle bundle = new Bundle();
        bundle.putString(KEY_STYLE, style);
        bundle.putString(KEY_BACKGROUND, background);
        bundle.putInt(KEY_FPS, fps);
        bundle.putFloat(KEY_TEXT_SCALE, textScale);
        bundle.putInt(KEY_OFFSET_MS, offsetMs);
        bundle.putBoolean(KEY_SHOW_TRANSLATION, showTranslation);
        bundle.putBoolean(KEY_DOUBLE_TAP_SWITCH, doubleTapSwitchStyle);
        bundle.putBoolean(KEY_AOD, aodEnabled);
        bundle.putBoolean(KEY_NATIVE_CONTROLS, showNativeControls);
        bundle.putBoolean(KEY_REDUCED_MOTION, reducedMotion);
        bundle.putString(KEY_TUNINGS, tuningsJson);
        bundle.putStringArrayList(KEY_CYCLE_STYLES, new ArrayList<>(cycleStyles));
        bundle.putBoolean(KEY_AUTO_HIDE_CONTROLS, autoHideControls);
        return bundle;
    }

    public static RearSettings fromBundle(Bundle bundle) {
        if (bundle == null) {
            return defaults();
        }
        RearSettings fallback = defaults();
        return new RearSettings(
                bundle.getString(KEY_STYLE, fallback.style),
                bundle.getString(KEY_BACKGROUND, fallback.background),
                bundle.getInt(KEY_FPS, fallback.fps),
                bundle.getFloat(KEY_TEXT_SCALE, fallback.textScale),
                bundle.getInt(KEY_OFFSET_MS, fallback.offsetMs),
                bundle.getBoolean(KEY_SHOW_TRANSLATION, fallback.showTranslation),
                bundle.getBoolean(KEY_DOUBLE_TAP_SWITCH, fallback.doubleTapSwitchStyle),
                bundle.getBoolean(KEY_AOD, fallback.aodEnabled),
                bundle.getBoolean(KEY_NATIVE_CONTROLS, fallback.showNativeControls),
                bundle.getBoolean(KEY_REDUCED_MOTION, fallback.reducedMotion),
                bundle.getString(KEY_TUNINGS, fallback.tuningsJson),
                bundle.getStringArrayList(KEY_CYCLE_STYLES),
                bundle.getBoolean(KEY_AUTO_HIDE_CONTROLS, fallback.autoHideControls));
    }

    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        try {
            json.put(KEY_STYLE, style);
            json.put(KEY_BACKGROUND, background);
            json.put(KEY_FPS, fps);
            json.put(KEY_TEXT_SCALE, (double) textScale);
            json.put(KEY_OFFSET_MS, offsetMs);
            json.put(KEY_SHOW_TRANSLATION, showTranslation);
            json.put(KEY_DOUBLE_TAP_SWITCH, doubleTapSwitchStyle);
            json.put(KEY_AOD, aodEnabled);
            json.put(KEY_NATIVE_CONTROLS, showNativeControls);
            json.put(KEY_REDUCED_MOTION, reducedMotion);
            json.put(KEY_TUNINGS, tuningsJson);
            json.put(KEY_CYCLE_STYLES, new JSONArray(cycleStyles));
            json.put(KEY_AUTO_HIDE_CONTROLS, autoHideControls);
        } catch (Throwable ignored) {
            // Values above are all finite primitives; nothing can fail here.
        }
        return json;
    }

    public static RearSettings fromJson(JSONObject json) {
        if (json == null) {
            return defaults();
        }
        RearSettings fallback = defaults();
        JSONArray cycle = json.optJSONArray(KEY_CYCLE_STYLES);
        List<String> cycleStyles = Collections.emptyList();
        if (cycle != null) {
            cycleStyles = new ArrayList<>(cycle.length());
            for (int i = 0; i < cycle.length(); i++) {
                String id = cycle.optString(i, null);
                if (id != null) {
                    cycleStyles.add(id);
                }
            }
        }
        return new RearSettings(
                json.optString(KEY_STYLE, fallback.style),
                json.optString(KEY_BACKGROUND, fallback.background),
                json.optInt(KEY_FPS, fallback.fps),
                (float) json.optDouble(KEY_TEXT_SCALE, fallback.textScale),
                json.optInt(KEY_OFFSET_MS, fallback.offsetMs),
                json.optBoolean(KEY_SHOW_TRANSLATION, fallback.showTranslation),
                json.optBoolean(KEY_DOUBLE_TAP_SWITCH, fallback.doubleTapSwitchStyle),
                json.optBoolean(KEY_AOD, fallback.aodEnabled),
                json.optBoolean(KEY_NATIVE_CONTROLS, fallback.showNativeControls),
                json.optBoolean(KEY_REDUCED_MOTION, fallback.reducedMotion),
                json.optString(KEY_TUNINGS, fallback.tuningsJson),
                cycleStyles,
                json.optBoolean(KEY_AUTO_HIDE_CONTROLS, fallback.autoHideControls));
    }

    private static String sanitizeStyle(String value) {
        return STYLES.contains(value) ? value : DEFAULT_STYLE;
    }

    private static String sanitizeBackground(String value) {
        // "url" was the removed custom-image background; old settings fall back safely.
        return BACKGROUNDS.contains(value) ? value : DEFAULT_BACKGROUND;
    }

    /** Keeps only entries whose key is a known style and whose value is a JSONObject. */
    private static String sanitizeTuningsJson(String value) {
        if (value == null || value.isEmpty()) {
            return DEFAULT_TUNINGS_JSON;
        }
        JSONObject parsed;
        try {
            parsed = new JSONObject(value);
        } catch (Throwable t) {
            return DEFAULT_TUNINGS_JSON;
        }
        JSONObject clean = new JSONObject();
        Iterator<String> keys = parsed.keys();
        while (keys.hasNext()) {
            String key = keys.next();
            JSONObject tuning = parsed.optJSONObject(key);
            if (STYLES.contains(key) && tuning != null) {
                try {
                    clean.put(key, tuning);
                } catch (Throwable ignored) {
                    // Skip an unserializable entry rather than discarding the whole table.
                }
            }
        }
        return clean.toString();
    }

    /** Drops unknown styles and duplicates while preserving order. */
    private static List<String> sanitizeCycleStyles(List<String> value) {
        if (value == null || value.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> seen = new LinkedHashSet<>();
        for (String id : value) {
            if (STYLES.contains(id)) {
                seen.add(id);
            }
        }
        return seen.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(seen));
    }

    private static float clampScale(float value) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return 1.0f;
        }
        return Math.max(0.7f, Math.min(1.4f, value));
    }

    private static int clampOffset(int value) {
        return Math.max(-1000, Math.min(1000, value));
    }
}
