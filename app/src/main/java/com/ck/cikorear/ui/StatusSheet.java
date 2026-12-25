package com.ck.cikorear.ui;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ck.cikorear.config.HookStatus;
import com.ck.cikorear.config.SettingsStore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Diagnostic bottom sheet showing which hook layers actually took effect in subscreencenter. */
public final class StatusSheet {

    private static final float SHEET_RADIUS_DP = 28f;
    private static final float ROW_GAP_DP = 3f;
    private static final String SCOPE = "com.xiaomi.subscreencenter";

    private StatusSheet() {
    }

    public static Dialog show(Activity activity, Palette palette, HookStatus status,
                              Runnable onRefreshed) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.shape(activity, palette.surfaceContainer,
                new float[]{SHEET_RADIUS_DP, SHEET_RADIUS_DP, 0f, 0f}));
        root.setPadding(0, Ui.dp(activity, 8), 0, Ui.dp(activity, 14));
        root.addView(OptionSheet.dragHandle(activity, palette));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(Ui.dp(activity, 24), Ui.dp(activity, 6),
                Ui.dp(activity, 20), Ui.dp(activity, 12));

        LinearLayout titles = new LinearLayout(activity);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.text(activity, "激活状态", 20f, palette.onSurface, Ui.semibold()));
        TextView scopeText = Ui.text(activity, "作用域 " + SCOPE, 12f,
                palette.onSurfaceVariant, null);
        scopeText.setPadding(0, Ui.dp(activity, 3), 0, 0);
        titles.addView(scopeText);
        titles.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(titles);

        TextView summary = Ui.text(activity, "", 12f, palette.onPrimaryContainer, Ui.semibold());
        summary.setBackground(Ui.pill(activity, palette.primaryContainer, 16f));
        summary.setGravity(Gravity.CENTER);
        summary.setPadding(Ui.dp(activity, 11), Ui.dp(activity, 5),
                Ui.dp(activity, 11), Ui.dp(activity, 5));
        header.addView(summary);
        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int side = Ui.dp(activity, 20);
        list.setPaddingRelative(side, 0, side, 0);
        root.addView(OptionSheet.cappedScroll(activity, list));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setPaddingRelative(side, Ui.dp(activity, 12), side, 0);
        TextView refresh = Ui.text(activity, "刷新状态", 14f, palette.onPrimary, Ui.semibold());
        refresh.setBackground(Ui.pill(activity, palette.primary, 20f));
        refresh.setGravity(Gravity.CENTER);
        refresh.setPadding(Ui.dp(activity, 20), Ui.dp(activity, 10),
                Ui.dp(activity, 20), Ui.dp(activity, 10));
        actions.addView(refresh);
        root.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Dialog dialog = OptionSheet.baseDialog(activity, palette, root, null);
        render(activity, palette, list, summary, status == null ? HookStatus.empty() : status);
        refresh.setOnClickListener(v -> {
            HookStatus fresh = SettingsStore.loadStatus(activity);
            render(activity, palette, list, summary, fresh);
            if (onRefreshed != null) {
                onRefreshed.run();
            }
        });
        return dialog;
    }

    private static void render(Activity activity, Palette palette, LinearLayout list,
                               TextView summary, HookStatus status) {
        list.removeAllViews();
        int[] pillColors = statusPillColors(palette, status);
        summary.setTextColor(pillColors[1]);
        summary.setBackground(Ui.pill(activity, pillColors[0], 16f));
        summary.setText(statusPillText(status));

        addRow(activity, palette, list, 0, 8, "模块加载",
                status.hookLoaded ? "已加载" : "未加载", status.hookLoaded);
        addRow(activity, palette, list, 1, 8, "白名单 Hook · MusicController",
                yesNo(status.whitelistHooked), status.whitelistHooked);
        addRow(activity, palette, list, 2, 8, "映射层 Hook",
                yesNo(status.mappingHooked), status.mappingHooked);
        addRow(activity, palette, list, 3, 8, "命中类名",
                status.mappingClassName.isEmpty() ? "—" : status.mappingClassName, null);
        addRow(activity, palette, list, 4, 8, "MAML 覆盖层 Hook",
                yesNo(status.mamlHooked), status.mamlHooked);
        addRow(activity, palette, list, 5, 8, "背屏挂载状态",
                status.overlayMounted ? "已挂载" : "未挂载", status.overlayMounted);
        addRow(activity, palette, list, 6, 8, "最近上报", formatTime(status.updatedAtMs), null);
        addRow(activity, palette, list, 7, 8, "最近异常",
                status.lastError.isEmpty() ? "无" : status.lastError,
                status.lastError.isEmpty() ? null : Boolean.FALSE);
    }

    /** Mirrors the header capsule's activation semantics. */
    public static String statusPillText(HookStatus status) {
        if (status == null || !status.hookLoaded) {
            return "等待激活";
        }
        if (status.overlayMounted) {
            return "背屏已就绪";
        }
        if (status.whitelistHooked) {
            return "已激活 · 待唤醒";
        }
        return "部分降级";
    }

    /** Returns {background, foreground} for the status capsule, shared with MainActivity. */
    public static int[] statusPillColors(Palette palette, HookStatus status) {
        if (status != null && status.hookLoaded) {
            if (status.overlayMounted || status.whitelistHooked) {
                return new int[]{palette.primaryContainer, palette.onPrimaryContainer};
            }
            return palette.dark
                    ? new int[]{0xFF5C3D1E, 0xFFFFDCA8}
                    : new int[]{0xFFFFE0A8, 0xFF6B4200};
        }
        return new int[]{palette.surfaceContainerHigh, palette.onSurfaceVariant};
    }

    private static void addRow(Activity activity, Palette palette, LinearLayout list,
                               int index, int total, String label, String value, Boolean positive) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.segment(activity, palette, index, total, palette.surfaceContainerHigh));
        row.setPadding(Ui.dp(activity, 16), Ui.dp(activity, 13),
                Ui.dp(activity, 16), Ui.dp(activity, 13));

        TextView key = Ui.text(activity, label, 14f, palette.onSurfaceVariant, Ui.medium());
        key.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(key);

        int color = positive == null ? palette.onSurface
                : (positive ? palette.primary : 0xFFD98A55);
        TextView val = Ui.text(activity, value, 14f, color, Ui.semibold());
        val.setPadding(Ui.dp(activity, 12), 0, 0, 0);
        row.addView(val);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = index == 0 ? 0 : Ui.dp(activity, ROW_GAP_DP);
        list.addView(row, params);
    }

    private static String yesNo(boolean value) {
        return value ? "已命中" : "未命中";
    }

    private static String formatTime(long timestampMs) {
        if (timestampMs <= 0L) {
            return "尚未上报";
        }
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(timestampMs));
    }
}
