package com.ck.cikorear;

import android.app.Activity;
import android.app.Dialog;
import android.database.ContentObserver;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import com.ck.cikorear.config.HookStatus;
import com.ck.cikorear.config.RearSettings;
import com.ck.cikorear.config.SettingsProvider;
import com.ck.cikorear.config.SettingsStore;
import com.ck.cikorear.ui.Md3Switch;
import com.ck.cikorear.ui.OptionSheet;
import com.ck.cikorear.ui.Palette;
import com.ck.cikorear.ui.RearPreviewView;
import com.ck.cikorear.ui.StatusSheet;
import com.ck.cikorear.ui.StyleTuningSheet;
import com.ck.cikorear.ui.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Settings page rebuilt on Ciko's MD3E design language: edge-to-edge layout, a tinted status card,
 * 22/6 dp segmented groups, pill switches, expressive sliders and rounded bottom sheets instead of
 * the platform spinner. Every change is persisted immediately.
 */
public class MainActivity extends Activity {

    private static final float ROW_GAP_DP = 3f;

    private RearSettings settings = RearSettings.defaults();
    private Palette colors;
    private boolean binding = true;
    private HookStatus hookStatus = HookStatus.empty();

    private TextView statusPill;
    private PickerRow styleRow;
    private PickerRow tuningRow;
    private PickerRow backgroundRow;
    private PickerRow fpsRow;
    private TextView scaleValue;
    private TextView offsetValue;
    private SeekBar scaleBar;
    private SeekBar offsetBar;

    private Md3Switch translationSwitch;
    private Md3Switch reducedMotionSwitch;
    private Md3Switch aodSwitch;
    private Md3Switch controlsSwitch;
    private Md3Switch autoHideSwitch;
    /** Always-on rear-screen preview running the real Folia engine with a looping demo track. */
    private RearPreviewView previewView;
    /** Live option sheet, dismissed in {@link #onDestroy()} so a rotation cannot leak its window. */
    private Dialog sheet;
    private ContentObserver statusObserver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = SettingsStore.load(this);
        hookStatus = SettingsStore.loadStatus(this);
        colors = Palette.of(this);
        // The DecorView only exists after setContentView(), and Window.getInsetsController()
        // dereferences it, so edge-to-edge must be applied afterwards.
        setContentView(buildContent());
        edgeToEdge();
        binding = false;
        syncControls();
        refreshPreview();
        registerStatusObserver();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (binding) {
            return;
        }
        settings = SettingsStore.load(this);
        hookStatus = SettingsStore.loadStatus(this);
        syncControls();
        syncStatusPill();
        refreshPreview();
        if (previewView != null) {
            previewView.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (previewView != null) {
            previewView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        unregisterStatusObserver();
        dismissSheet();
        if (previewView != null) {
            previewView.release();
        }
        super.onDestroy();
    }

    private void registerStatusObserver() {
        if (statusObserver != null) {
            return;
        }
        statusObserver = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange) {
                hookStatus = SettingsStore.loadStatus(MainActivity.this);
                syncStatusPill();
            }
        };
        try {
            getContentResolver().registerContentObserver(
                    SettingsProvider.STATUS_URI, false, statusObserver);
        } catch (Throwable ignored) {
            // Provider may be unavailable during early boot.
        }
    }

    private void unregisterStatusObserver() {
        if (statusObserver == null) {
            return;
        }
        try {
            getContentResolver().unregisterContentObserver(statusObserver);
        } catch (Throwable ignored) {
            // Process teardown already dropped it.
        }
        statusObserver = null;
    }

    private void syncStatusPill() {
        if (statusPill == null) {
            return;
        }
        String label = StatusSheet.statusPillText(hookStatus);
        int[] pillColors = StatusSheet.statusPillColors(colors, hookStatus);
        statusPill.setText(label);
        statusPill.setTextColor(pillColors[1]);
        statusPill.setBackground(Ui.pill(this, pillColors[0], 18f));
        statusPill.setContentDescription("激活状态：" + label + "，点击查看详情");
    }

    /** Transparent bars with icon brightness following the active palette. */
    private void edgeToEdge() {
        Window window = getWindow();
        if (window == null) {
            return;
        }
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setNavigationBarContrastEnforced(false);
        window.setDecorFitsSystemWindows(false);
        if (window.peekDecorView() == null) {
            // No DecorView yet: Window.getInsetsController() would throw on a null decor.
            return;
        }
        WindowInsetsController controller = window.getInsetsController();
        if (controller != null) {
            int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(colors.dark ? 0 : lightBars, lightBars);
        }
    }

    // ---------------------------------------------------------------- layout

    private View buildContent() {
        // Vertical split: fixed title + live preview on top, scrollable settings below.
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colors.background);
        root.setClipToPadding(false);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            view.setPadding(bars.left, Ui.dp(this, 14) + bars.top, bars.right, 0);
            return insets;
        });

        LinearLayout fixed = new LinearLayout(this);
        fixed.setOrientation(LinearLayout.VERTICAL);

        View header = headerRow();
        header.setPadding(Ui.dp(this, 20), 0, Ui.dp(this, 20), 0);
        fixed.addView(header, matchWrap(0));

        previewView = new RearPreviewView(this);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.leftMargin = Ui.dp(this, 16);
        previewParams.rightMargin = Ui.dp(this, 16);
        previewParams.topMargin = Ui.dp(this, 8);
        previewParams.bottomMargin = Ui.dp(this, 8);
        fixed.addView(previewView, previewParams);

        root.addView(fixed, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(colors.background);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(Ui.dp(this, 20), 0, Ui.dp(this, 20), 0);
        scroll.addView(column, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // The fixed header consumes the status bar; the scroll view only needs the gesture inset.
        final int insetBottom = Ui.dp(this, 28);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            view.setPadding(0, 0, 0, insetBottom + bars.bottom);
            return insets;
        });

        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        sectionTitle(column, "播放外观");
        LinearLayout look = newGroup();
        styleRow = pickerRow(look, 0, 4, R.drawable.ic_lyrics, "歌词样式",
                RearSettings.styleLabel(settings.style), this::showStyleSheet);
        tuningRow = pickerRow(look, 1, 4, R.drawable.ic_tune, "样式专属参数",
                tuningSummary(), this::showStyleTuningSheet);
        backgroundRow = pickerRow(look, 2, 4, R.drawable.ic_background, "动态背景",
                RearSettings.backgroundLabel(settings.background), this::showBackgroundSheet);
        fpsRow = pickerRow(look, 3, 4, R.drawable.ic_fps, "刷新率上限",
                fpsLabel(settings.fps), this::showFpsSheet);
        column.addView(look, matchWrap(0));

        sectionTitle(column, "排版");
        scaleBar = buildSlider(70, Math.round((settings.textScale - 0.7f) * 100f));
        scaleValue = sliderCard(column, R.drawable.ic_text_size, "字号缩放",
                "整体歌词字号倍数", "1.00x", scaleBar);
        scaleBar.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float scale = Math.min(1.4f, Math.max(0.7f, 0.7f + progress / 100f));
                scaleValue.setText(String.format(Locale.US, "%.2fx", scale));
                if (binding) {
                    return;
                }
                settings = settings.withTextScale(scale);
                if (fromUser) {
                    persist();
                }
                refreshPreview();
            }
        });

        offsetBar = buildSlider(20, Math.round((settings.offsetMs + 1000) / 100f));
        offsetValue = sliderCard(column, R.drawable.ic_offset, "歌词偏移",
                "正值提前，负值延后", formatOffset(0), offsetBar);
        offsetBar.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int offset = -1000 + progress * 100;
                offsetValue.setText(formatOffset(offset));
                if (binding) {
                    return;
                }
                settings = settings.withOffsetMs(offset);
                if (fromUser) {
                    persist();
                }
                refreshPreview();
            }
        });

        sectionTitle(column, "显示与交互");
        LinearLayout display = newGroup();
        translationSwitch = toggleRow(display, 0, 5, R.drawable.ic_translate, "显示译文",
                "逐行显示翻译文本", settings.showTranslation, value -> {
                    settings = settings.withShowTranslation(value);
                    persist();
                    refreshPreview();
                });
        reducedMotionSwitch = toggleRow(display, 1, 5, R.drawable.ic_motion_off, "静态省电模式",
                "停止背景与歌词持续动效以省电", settings.reducedMotion, value -> {
                    settings = settings.withReducedMotion(value);
                    persist();
                    refreshPreview();
                });
        aodSwitch = toggleRow(display, 2, 5, R.drawable.ic_aod, "息屏 AOD 降帧",
                "仅息屏时降级动效", settings.aodEnabled, value -> {
                    settings = settings.withAodEnabled(value);
                    persist();
                    refreshPreview();
                });
        controlsSwitch = toggleRow(display, 3, 5, R.drawable.ic_controls, "右下角播放按钮",
                "轻点播控，长按展开上下曲", settings.showNativeControls, value -> {
                    settings = settings.withShowNativeControls(value);
                    persist();
                    refreshPreview();
                    syncDependentControls();
                });
        autoHideSwitch = toggleRow(display, 4, 5, R.drawable.ic_auto_hide, "播放按钮自动隐藏",
                "轻点背屏显隐，3.5 秒后自动收起", settings.autoHideControls, value -> {
                    settings = settings.withAutoHideControls(value);
                    persist();
                    refreshPreview();
                });
        column.addView(display, matchWrap(0));

        TextView footer = Ui.text(this, "Folia 0.7.2 引擎 · AGPL-3.0", 11f,
                colors.onSurfaceVariant, Ui.medium());
        footer.setGravity(Gravity.CENTER);
        footer.setFontFeatureSettings("tnum");
        footer.setPadding(0, Ui.dp(this, 26), 0, Ui.dp(this, 10));
        column.addView(footer, matchWrap(0));

        return root;
    }

    private View headerRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = Ui.text(this, "栖歌背屏", 26f, colors.onSurface, Ui.bold());
        title.setLetterSpacing(-0.2f / 26f);
        row.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusPill = Ui.text(this, "等待激活", 11f, colors.onPrimaryContainer, Ui.medium());
        statusPill.setLetterSpacing(0.02f);
        statusPill.setGravity(Gravity.CENTER);
        statusPill.setPadding(Ui.dp(this, 11), Ui.dp(this, 5), Ui.dp(this, 11), Ui.dp(this, 5));
        statusPill.setOnClickListener(v -> showStatusSheet());
        syncStatusPill();
        row.addView(statusPill);
        return row;
    }

    private void sectionTitle(LinearLayout column, String label) {
        TextView view = Ui.text(this, label, 12f, colors.primary, Ui.medium());
        view.setLetterSpacing(0.02f);
        view.setFontFeatureSettings("tnum");
        view.setPadding(Ui.dp(this, 6), Ui.dp(this, 24), 0, Ui.dp(this, 8));
        column.addView(view, matchWrap(0));
    }

    private LinearLayout newGroup() {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);
        return group;
    }

    private void addRow(LinearLayout group, int index, View row) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = index == 0 ? 0 : Ui.dp(this, ROW_GAP_DP);
        group.addView(row, params);
    }

    /** Returns the row and its value/subtitle view so callers can refresh it after a sheet pick. */
    private PickerRow pickerRow(LinearLayout group, int index, int total, int iconRes,
                                String title, String value, Runnable onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.interactive(this, colors, index, total, colors.surfaceContainer));
        row.setPadding(Ui.dp(this, 18), Ui.dp(this, 15), Ui.dp(this, 14), Ui.dp(this, 15));
        row.setOnClickListener(view -> onClick.run());

        row.addView(Ui.icon(this, iconRes, colors.primary, 24f));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.leftMargin = Ui.dp(this, 15);
        texts.setLayoutParams(textParams);

        TextView titleView = Ui.text(this, title, 16f, colors.onSurface, Ui.semibold());
        texts.addView(titleView);

        TextView valueView = Ui.text(this, value, 13f, colors.onSurfaceVariant, null);
        valueView.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(valueView);
        row.addView(texts);

        ImageView chevron = Ui.icon(this, R.drawable.ic_chevron, colors.onSurfaceVariant, 20f);
        LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(
                Ui.dp(this, 20), Ui.dp(this, 20));
        chevronParams.leftMargin = Ui.dp(this, 8);
        row.addView(chevron, chevronParams);

        addRow(group, index, row);
        return new PickerRow(row, valueView);
    }

    private Md3Switch toggleRow(LinearLayout group, int index, int total, int iconRes,
                                String title, String subtitle, boolean checked,
                                ValueListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.interactive(this, colors, index, total, colors.surfaceContainer));
        row.setPadding(Ui.dp(this, 18), Ui.dp(this, 13), Ui.dp(this, 16), Ui.dp(this, 13));

        row.addView(Ui.icon(this, iconRes, colors.primary, 24f));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.leftMargin = Ui.dp(this, 15);
        texts.setLayoutParams(textParams);
        texts.addView(Ui.text(this, title, 16f, colors.onSurface, Ui.semibold()));
        TextView hint = Ui.text(this, subtitle, 13f, colors.onSurfaceVariant, null);
        hint.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(hint);
        row.addView(texts);

        Md3Switch toggle = new Md3Switch(this, colors);
        toggle.setChecked(checked, false);
        toggle.setOnCheckedChangeListener(value -> {
            if (!binding) {
                listener.onChange(value);
            }
        });
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.leftMargin = Ui.dp(this, 12);
        row.addView(toggle, toggleParams);

        // The whole row is the switch target, not just the 50 dp track.
        row.setOnClickListener(view -> toggle.toggleFromUser());

        addRow(group, index, row);
        return toggle;
    }

    /** Returns the value badge so callers can refresh it after a settings reload. */
    private TextView sliderCard(LinearLayout column, int iconRes, String title, String hint,
                                String badge, SeekBar bar) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.segment(this, colors, 0, 1, colors.surfaceContainer));
        card.setPadding(Ui.dp(this, 18), Ui.dp(this, 14), Ui.dp(this, 18), Ui.dp(this, 10));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Ui.icon(this, iconRes, colors.primary, 24f));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textParams.leftMargin = Ui.dp(this, 15);
        texts.setLayoutParams(textParams);
        texts.addView(Ui.text(this, title, 16f, colors.onSurface, Ui.semibold()));
        TextView hintView = Ui.text(this, hint, 13f, colors.onSurfaceVariant, null);
        hintView.setPadding(0, Ui.dp(this, 3), 0, 0);
        texts.addView(hintView);
        head.addView(texts);

        TextView badgeView = Ui.badge(this, colors, 13f);
        badgeView.setText(badge);
        head.addView(badgeView);

        card.addView(head, matchWrap(0));

        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 34));
        barParams.topMargin = Ui.dp(this, 8);
        card.addView(bar, barParams);

        column.addView(card, matchWrap(6));
        return badgeView;
    }

    // ---------------------------------------------------------------- sliders

    private SeekBar buildSlider(int max, int progress) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(Math.max(0, Math.min(max, progress)));
        bar.setProgressDrawable(sliderTrack());
        bar.setThumb(sliderThumb());
        bar.setThumbOffset(0);
        bar.setSplitTrack(false);
        bar.setPadding(Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8), Ui.dp(this, 8));
        bar.setBackground(null);
        return bar;
    }

    /** 6 dp rounded track: outlineVariant rail + primary progress, both clipped by ClipDrawable. */
    private Drawable sliderTrack() {
        GradientDrawable rail = Ui.pill(this, Ui.withAlpha(colors.outlineVariant, 0.85f), 3f);
        GradientDrawable fill = Ui.pill(this, colors.primary, 3f);
        ClipDrawable clip = new ClipDrawable(fill, Gravity.START, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{rail, clip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        int height = Ui.dp(this, 6);
        layers.setLayerHeight(0, height);
        layers.setLayerGravity(0, Gravity.CENTER_VERTICAL);
        layers.setLayerHeight(1, height);
        layers.setLayerGravity(1, Gravity.CENTER_VERTICAL);
        return layers;
    }

    private Drawable sliderThumb() {
        GradientDrawable thumb = Ui.pill(this, colors.primary, 2f);
        thumb.setSize(Ui.dp(this, 4), Ui.dp(this, 24));
        return thumb;
    }

    // ---------------------------------------------------------------- sheets

    private void dismissSheet() {
        if (sheet != null) {
            if (sheet.isShowing()) {
                sheet.dismiss();
            }
            sheet = null;
        }
    }

    private void showStatusSheet() {
        dismissSheet();
        sheet = StatusSheet.show(this, colors, SettingsStore.loadStatus(this), () -> {
            hookStatus = SettingsStore.loadStatus(this);
            syncStatusPill();
        });
    }

    private void showStyleSheet() {
        dismissSheet();
        final List<String> labels = new ArrayList<>();
        for (String style : RearSettings.STYLES) {
            labels.add(RearSettings.styleLabel(style));
        }
        int selected = Math.max(0, RearSettings.STYLES.indexOf(settings.style));
        sheet = OptionSheet.show(this, colors, "歌词样式", labels, selected, index -> {
            settings = settings.withStyle(RearSettings.STYLES.get(index));
            persist();
            refreshPreview();
            syncDependentControls();
            if (styleRow != null) {
                styleRow.value.setText(labels.get(index));
            }
        });
    }

    private void showStyleTuningSheet() {
        dismissSheet();
        sheet = StyleTuningSheet.show(this, colors, settings, json -> {
            settings = settings.withTuningsJson(json);
            persist();
            refreshPreview();
            syncDependentControls();
        });
    }

    private void showBackgroundSheet() {
        dismissSheet();
        final List<String> labels = new ArrayList<>();
        for (String background : RearSettings.BACKGROUNDS) {
            labels.add(RearSettings.backgroundLabel(background));
        }
        int selected = Math.max(0, RearSettings.BACKGROUNDS.indexOf(settings.background));
        sheet = OptionSheet.show(this, colors, "动态背景", labels, selected, index -> {
            settings = settings.withBackground(RearSettings.BACKGROUNDS.get(index));
            persist();
            refreshPreview();
            if (backgroundRow != null) {
                backgroundRow.value.setText(labels.get(index));
            }
        });
    }

    private void showFpsSheet() {
        dismissSheet();
        List<String> labels = new ArrayList<>();
        labels.add("30 fps · 省电");
        labels.add("60 fps · 顺滑");
        int selected = settings.fps == 60 ? 1 : 0;
        sheet = OptionSheet.show(this, colors, "刷新率上限", labels, selected, index -> {
            settings = settings.withFps(index == 1 ? 60 : 30);
            persist();
            refreshPreview();
            if (fpsRow != null) {
                fpsRow.value.setText(fpsLabel(settings.fps));
            }
        });
    }

    // ---------------------------------------------------------------- state

    private void syncControls() {
        binding = true;
        if (styleRow != null) {
            styleRow.value.setText(RearSettings.styleLabel(settings.style));
        }
        if (backgroundRow != null) {
            backgroundRow.value.setText(RearSettings.backgroundLabel(settings.background));
        }
        if (fpsRow != null) {
            fpsRow.value.setText(fpsLabel(settings.fps));
        }
        if (scaleBar != null) {
            scaleBar.setProgress(Math.round((settings.textScale - 0.7f) * 100f));
        }
        if (scaleValue != null) {
            scaleValue.setText(String.format(Locale.US, "%.2fx", settings.textScale));
        }
        if (offsetBar != null) {
            offsetBar.setProgress(Math.round((settings.offsetMs + 1000) / 100f));
        }
        if (offsetValue != null) {
            offsetValue.setText(formatOffset(settings.offsetMs));
        }
        if (translationSwitch != null) {
            translationSwitch.setChecked(settings.showTranslation, false);
        }
        if (reducedMotionSwitch != null) {
            reducedMotionSwitch.setChecked(settings.reducedMotion, false);
        }
        if (aodSwitch != null) {
            aodSwitch.setChecked(settings.aodEnabled, false);
        }
        if (controlsSwitch != null) {
            controlsSwitch.setChecked(settings.showNativeControls, false);
        }
        if (autoHideSwitch != null) {
            autoHideSwitch.setChecked(settings.autoHideControls, false);
        }
        binding = false;
        syncDependentControls();
    }

    private void syncDependentControls() {
        if (tuningRow != null) {
            tuningRow.value.setText(tuningSummary());
        }
        if (autoHideSwitch != null && autoHideSwitch.getParent() instanceof View) {
            View row = (View) autoHideSwitch.getParent();
            boolean enabled = settings.showNativeControls;
            row.setEnabled(enabled);
            row.setAlpha(enabled ? 1f : 0.45f);
        }
    }

    private String tuningSummary() {
        return settings.hasCustomTuning(settings.style)
                ? "已自定义参数" : "默认参数 · 调整当前样式细节";
    }

    private void persist() {
        SettingsStore.save(this, settings);
        getContentResolver().notifyChange(SettingsProvider.URI, null);
    }

    /** Pushes the current settings into the fixed preview card without leaving the page. */
    private void refreshPreview() {
        if (previewView != null) {
            previewView.applySettings(settings);
        }
    }

    private static String fpsLabel(int fps) {
        return fps == 60 ? "60 fps · 顺滑" : "30 fps · 省电";
    }

    private static String formatOffset(int offset) {
        return String.format(Locale.US, "%+d ms", offset);
    }

    private LinearLayout.LayoutParams matchWrap(int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = Ui.dp(this, topMarginDp);
        return params;
    }

    private static final class PickerRow {
        final View row;
        final TextView value;

        PickerRow(View row, TextView value) {
            this.row = row;
            this.value = value;
        }
    }

    private interface ValueListener {
        void onChange(boolean value);
    }

    private abstract static class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }
}
