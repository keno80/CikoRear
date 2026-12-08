package com.ck.cikorear.config;

import android.os.Bundle;

import org.json.JSONObject;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public static final String DEFAULT_STYLE = "classic";
    public static final String DEFAULT_BACKGROUND = "monet";

    /** Engine registry order (15 styles, see ENGINE_PROTOCOL.md §2). */
    public static final List<String> STYLES = Collections.unmodifiableList(Arrays.asList(
            "classic", "fume", "partita", "cadenza", "claddagh",
            "diorama", "hanabi", "lumiere", "monet", "nebbia",
            "pendolo", "sonnet", "still", "tempera", "tilt"));

    /** Engine registry order (6 backgrounds, see ENGINE_PROTOCOL.md §3). */
    public static final List<String> BACKGROUNDS = Collections.unmodifiableList(Arrays.asList(
            "common", "monet", "nomand", "latent", "sora", "url"));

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
        BACKGROUND_LABELS.put("url", "自定义图");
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

    private RearSettings(String style, String background, int fps, float textScale, int offsetMs,
                         boolean showTranslation, boolean doubleTapSwitchStyle, boolean aodEnabled,
                         boolean showNativeControls) {
        this.style = sanitizeStyle(style);
        this.background = sanitizeBackground(background);
        this.fps = fps == 60 ? 60 : 30;
        this.textScale = clampScale(textScale);
        this.offsetMs = clampOffset(offsetMs);
        this.showTranslation = showTranslation;
        this.doubleTapSwitchStyle = doubleTapSwitchStyle;
        this.aodEnabled = aodEnabled;
        this.showNativeControls = showNativeControls;
    }

    public static RearSettings defaults() {
        return new RearSettings(DEFAULT_STYLE, DEFAULT_BACKGROUND, 30, 1.0f, 0,
                true, true, true, true);
    }

    public RearSettings withStyle(String value) {
        return new RearSettings(value, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withBackground(String value) {
        return new RearSettings(style, value, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withFps(int value) {
        return new RearSettings(style, background, value, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withTextScale(float value) {
        return new RearSettings(style, background, fps, value, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withOffsetMs(int value) {
        return new RearSettings(style, background, fps, textScale, value, showTranslation,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withShowTranslation(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, value,
                doubleTapSwitchStyle, aodEnabled, showNativeControls);
    }

    public RearSettings withDoubleTapSwitchStyle(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                value, aodEnabled, showNativeControls);
    }

    public RearSettings withAodEnabled(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, value, showNativeControls);
    }

    public RearSettings withShowNativeControls(boolean value) {
        return new RearSettings(style, background, fps, textScale, offsetMs, showTranslation,
                doubleTapSwitchStyle, aodEnabled, value);
    }

    /** Next style in registry order, wrapping around. */
    public String nextStyle() {
        int index = STYLES.indexOf(style);
        return STYLES.get((index + 1) % STYLES.size());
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
                bundle.getBoolean(KEY_NATIVE_CONTROLS, fallback.showNativeControls));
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
        return new RearSettings(
                json.optString(KEY_STYLE, fallback.style),
                json.optString(KEY_BACKGROUND, fallback.background),
                json.optInt(KEY_FPS, fallback.fps),
                (float) json.optDouble(KEY_TEXT_SCALE, fallback.textScale),
                json.optInt(KEY_OFFSET_MS, fallback.offsetMs),
                json.optBoolean(KEY_SHOW_TRANSLATION, fallback.showTranslation),
                json.optBoolean(KEY_DOUBLE_TAP_SWITCH, fallback.doubleTapSwitchStyle),
                json.optBoolean(KEY_AOD, fallback.aodEnabled),
                json.optBoolean(KEY_NATIVE_CONTROLS, fallback.showNativeControls));
    }

    private static String sanitizeStyle(String value) {
        return STYLES.contains(value) ? value : DEFAULT_STYLE;
    }

    private static String sanitizeBackground(String value) {
        return BACKGROUNDS.contains(value) ? value : DEFAULT_BACKGROUND;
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
