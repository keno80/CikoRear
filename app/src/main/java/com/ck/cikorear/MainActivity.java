package com.ck.cikorear;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import com.ck.cikorear.config.RearSettings;
import com.ck.cikorear.config.SettingsProvider;
import com.ck.cikorear.config.SettingsStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Minimal native settings page; every change is persisted immediately. */
public class MainActivity extends Activity {

    private static final int BACKGROUND = 0xFF0B1020;
    private static final int CARD = 0xFF141A2E;
    private static final int TEXT = 0xFFE8ECF8;
    private static final int MUTED = 0xFF8C96B4;
    private static final int ACCENT = 0xFF7AA2FF;

    private RearSettings settings = RearSettings.defaults();
    private boolean binding = true;

    private TextView scaleValue;
    private TextView offsetValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        settings = SettingsStore.load(this);
        setContentView(buildContent());
        binding = false;
        bindValues();
    }

    // ---------------------------------------------------------------- layout

    private View buildContent() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BACKGROUND);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(32));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("CikoRear");
        title.setTextColor(TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("小米背屏 · Folia 歌词渲染");
        subtitle.setTextColor(MUTED);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        subtitle.setPadding(0, dp(4), 0, dp(16));
        root.addView(subtitle);

        root.addView(statusCard());

        section(root, "歌词样式");
        spinner(root, styleLabels(), styleIndex(settings.style), position -> {
            if (binding) {
                return;
            }
            settings = settings.withStyle(RearSettings.STYLES.get(position));
            persist();
        });

        section(root, "动态背景");
        spinner(root, backgroundLabels(), RearSettings.BACKGROUNDS.indexOf(settings.background),
                position -> {
                    if (binding) {
                        return;
                    }
                    settings = settings.withBackground(RearSettings.BACKGROUNDS.get(position));
                    persist();
                });

        section(root, "帧率");
        List<String> fpsItems = new ArrayList<>();
        fpsItems.add("30 fps · 省电");
        fpsItems.add("60 fps · 顺滑");
        spinner(root, fpsItems, settings.fps == 60 ? 1 : 0, position -> {
            if (binding) {
                return;
            }
            settings = settings.withFps(position == 1 ? 60 : 30);
            persist();
        });

        section(root, "字号缩放");
        scaleValue = valueLabel(root);
        SeekBar scale = seekBar(root, 70, Math.round((settings.textScale - 0.7f) * 100f));
        scale.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                settings = settings.withTextScale(0.7f + progress / 100f);
                scaleValue.setText(String.format(Locale.US, "%.2fx", settings.textScale));
                if (fromUser) {
                    persist();
                }
            }
        });

        section(root, "歌词偏移");
        offsetValue = valueLabel(root);
        SeekBar offset = seekBar(root, 20, (settings.offsetMs + 1000) / 100);
        offset.setOnSeekBarChangeListener(new SimpleSeekListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                settings = settings.withOffsetMs(-1000 + progress * 100);
                offsetValue.setText(formatOffset(settings.offsetMs));
                if (fromUser) {
                    persist();
                }
            }
        });

        section(root, "显示");
        toggle(root, "显示译文", settings.showTranslation, value -> {
            settings = settings.withShowTranslation(value);
            persist();
        });
        toggle(root, "双击切换样式", settings.doubleTapSwitchStyle, value -> {
            settings = settings.withDoubleTapSwitchStyle(value);
            persist();
        });
        toggle(root, "息屏 AOD 降帧", settings.aodEnabled, value -> {
            settings = settings.withAodEnabled(value);
            persist();
        });
        toggle(root, "显示原生播控按钮", settings.showNativeControls, value -> {
            settings = settings.withShowNativeControls(value);
            persist();
        });

        TextView footer = new TextView(this);
        footer.setText("引擎：Folia 0.7.2 · AGPL-3.0");
        footer.setTextColor(MUTED);
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(24), 0, 0);
        root.addView(footer);

        return scroll;
    }

    private View statusCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(CARD, 18));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView heading = new TextView(this);
        heading.setText("运行状态");
        heading.setTextColor(TEXT);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        heading.setTypeface(heading.getTypeface(), android.graphics.Typeface.BOLD);
        card.addView(heading);

        TextView body = new TextView(this);
        body.setText("作用域：仅 com.xiaomi.subscreencenter\n"
                + "仅接管 com.ck.ciko 的背屏音乐卡片，其他播放器保持原生样式。\n"
                + "在 LSPosed 中启用模块并勾选作用域后重启背屏服务即可生效。");
        body.setTextColor(MUTED);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        body.setLineSpacing(dp(4), 1f);
        body.setPadding(0, dp(8), 0, 0);
        card.addView(body);
        return card;
    }

    private void section(LinearLayout root, String label) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextColor(MUTED);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        view.setPadding(dp(4), dp(20), 0, dp(8));
        root.addView(view);
    }

    private TextView valueLabel(LinearLayout root) {
        TextView value = new TextView(this);
        value.setTextColor(ACCENT);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        value.setGravity(Gravity.END);
        root.addView(value);
        return value;
    }

    private Spinner spinner(LinearLayout root, List<String> items, int selection,
                            PositionListener listener) {
        Spinner spinner = new Spinner(this);
        DarkAdapter adapter = new DarkAdapter(this, items);
        spinner.setAdapter(adapter);
        spinner.setSelection(Math.max(0, Math.min(items.size() - 1, selection)));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                listener.onSelected(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(4), 0, dp(4), 0);
        root.addView(spinner, params);
        return spinner;
    }

    private SeekBar seekBar(LinearLayout root, int max, int progress) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(Math.max(0, Math.min(max, progress)));
        bar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        bar.setThumbTintList(ColorStateList.valueOf(ACCENT));
        root.addView(bar);
        return bar;
    }

    private void toggle(LinearLayout root, String label, boolean checked, ToggleListener listener) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(rounded(CARD, 14));
        row.setPadding(dp(16), dp(12), dp(12), dp(12));

        TextView text = new TextView(this);
        text.setText(label);
        text.setTextColor(TEXT);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        text.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        Switch toggle = new Switch(this);
        toggle.setChecked(checked);
        toggle.setThumbTintList(ColorStateList.valueOf(ACCENT));
        toggle.setTrackTintList(ColorStateList.valueOf(0xFF2A3350));
        toggle.setOnCheckedChangeListener((button, value) -> {
            if (!binding) {
                listener.onToggle(value);
            }
        });
        row.addView(toggle);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(4), 0, dp(4));
        root.addView(row, params);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    // ---------------------------------------------------------------- state

    private void bindValues() {
        binding = true;
        if (scaleValue != null) {
            scaleValue.setText(String.format(Locale.US, "%.2fx", settings.textScale));
        }
        if (offsetValue != null) {
            offsetValue.setText(formatOffset(settings.offsetMs));
        }
        binding = false;
    }

    private void persist() {
        SettingsStore.save(this, settings);
        getContentResolver().notifyChange(SettingsProvider.URI, null);
    }

    private static int styleIndex(String style) {
        return Math.max(0, RearSettings.STYLES.indexOf(style));
    }

    private static List<String> styleLabels() {
        List<String> labels = new ArrayList<>();
        for (String style : RearSettings.STYLES) {
            labels.add(RearSettings.styleLabel(style));
        }
        return labels;
    }

    private static List<String> backgroundLabels() {
        List<String> labels = new ArrayList<>();
        for (String background : RearSettings.BACKGROUNDS) {
            labels.add(RearSettings.backgroundLabel(background));
        }
        return labels;
    }

    private static String formatOffset(int offset) {
        return String.format(Locale.US, "%+d ms", offset);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private interface ToggleListener {
        void onToggle(boolean value);
    }

    private interface PositionListener {
        void onSelected(int position);
    }

    private abstract static class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
        }
    }

    private static final class DarkAdapter extends ArrayAdapter<String> {

        DarkAdapter(Context context, List<String> items) {
            super(context, android.R.layout.simple_spinner_item, items);
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView view = (TextView) super.getView(position, convertView, parent);
            view.setTextColor(TEXT);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            view.setPadding(0, 0, 0, 0);
            return view;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            TextView view = (TextView) super.getDropDownView(position, convertView, parent);
            view.setTextColor(TEXT);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            view.setBackgroundColor(0xFF1A2138);
            int padding = Math.round(16 * getContext().getResources()
                    .getDisplayMetrics().density);
            view.setPadding(padding, padding, padding, padding);
            return view;
        }
    }
}
