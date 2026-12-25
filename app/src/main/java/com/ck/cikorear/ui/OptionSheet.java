package com.ck.cikorear.ui;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.ck.cikorear.R;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Ciko-style rounded bottom sheet used instead of the platform spinner. Top corners are 28 dp, a
 * 36 x 4 dp drag handle sits above the title, options reuse the 22/6 dp segmented-card geometry and
 * the currently selected row carries a {@code primaryContainer} highlight plus a check glyph.
 */
public final class OptionSheet {

    public interface OnPick {
        void onPick(int index);
    }

    public interface OnMultiConfirm {
        void onConfirm(Set<Integer> selectedIndices);
    }

    private static final float SHEET_RADIUS_DP = 28f;
    private static final float ROW_GAP_DP = 3f;
    private static final int BASE_TOP_DP = 8;
    private static final int BASE_BOTTOM_DP = 14;

    private OptionSheet() {
    }

    public static Dialog show(Activity activity, Palette palette, String title, List<String> labels,
                              int selectedIndex, OnPick onPick) {
        LinearLayout root = sheetRoot(activity, palette);
        root.addView(dragHandle(activity, palette));

        TextView heading = Ui.text(activity, title, 20f, palette.onSurface, Ui.semibold());
        heading.setPaddingRelative(Ui.dp(activity, 24), Ui.dp(activity, 6),
                Ui.dp(activity, 24), Ui.dp(activity, 14));
        root.addView(heading, matchWrap());

        final Dialog[] holder = new Dialog[1];
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int listPadding = Ui.dp(activity, 20);
        list.setPaddingRelative(listPadding, 0, listPadding, 0);
        for (int i = 0; i < labels.size(); i++) {
            boolean selected = i == selectedIndex;
            final int optionIndex = i;
            View row = optionRow(activity, palette, labels.get(i), selected, i, labels.size(),
                    v -> {
                        if (holder[0] != null) {
                            holder[0].dismiss();
                        }
                        onPick.onPick(optionIndex);
                    });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = i == 0 ? 0 : Ui.dp(activity, ROW_GAP_DP);
            list.addView(row, params);
        }
        root.addView(cappedScroll(activity, list));

        holder[0] = baseDialog(activity, palette, root, null);
        return holder[0];
    }

    /**
     * Multi-selection sheet for the double-tap style cycle pool. An empty result means "all styles".
     * Selections toggle immediately with a {@code primaryContainer} highlight and a check glyph.
     */
    public static Dialog showMulti(Activity activity, Palette palette, String title,
                                   String subtitle, List<String> labels,
                                   Set<Integer> selectedIndices, OnMultiConfirm onConfirm) {
        final Set<Integer> selected = new LinkedHashSet<>();
        if (selectedIndices != null) {
            selected.addAll(selectedIndices);
        }

        LinearLayout root = sheetRoot(activity, palette);
        root.addView(dragHandle(activity, palette));

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        int side = Ui.dp(activity, 24);
        header.setPaddingRelative(side, Ui.dp(activity, 6), side, Ui.dp(activity, 12));
        header.addView(Ui.text(activity, title, 20f, palette.onSurface, Ui.semibold()));
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView hint = Ui.text(activity, subtitle, 13f, palette.onSurfaceVariant, null);
            hint.setPadding(0, Ui.dp(activity, 3), 0, 0);
            header.addView(hint);
        }
        root.addView(header, matchWrap());

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int listPadding = Ui.dp(activity, 20);
        list.setPaddingRelative(listPadding, 0, listPadding, 0);
        final LinearLayout[] rows = new LinearLayout[labels.size()];
        for (int i = 0; i < labels.size(); i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(Ui.dp(activity, 54));
            row.setPaddingRelative(Ui.dp(activity, 18), Ui.dp(activity, 15),
                    Ui.dp(activity, 16), Ui.dp(activity, 15));
            renderOptionRow(row, activity, palette, labels.get(i), isHighlighted(selected, index),
                    index, labels.size());
            row.setOnClickListener(v -> {
                if (selected.isEmpty()) {
                    for (int j = 0; j < labels.size(); j++) {
                        selected.add(j);
                    }
                }
                if (selected.contains(index)) {
                    selected.remove(index);
                } else {
                    selected.add(index);
                }
                renderOptionRow(row, activity, palette, labels.get(index),
                        isHighlighted(selected, index), index, labels.size());
            });
            rows[i] = row;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = i == 0 ? 0 : Ui.dp(activity, ROW_GAP_DP);
            list.addView(row, params);
        }
        root.addView(cappedScroll(activity, list));

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        actions.setPaddingRelative(Ui.dp(activity, 20), Ui.dp(activity, 14),
                Ui.dp(activity, 20), 0);

        TextView allButton = Ui.text(activity, "全部样式", 14f, palette.onSurface, Ui.semibold());
        allButton.setBackground(Ui.pill(activity, palette.surfaceContainerHigh, 20f));
        allButton.setGravity(Gravity.CENTER);
        allButton.setPadding(Ui.dp(activity, 18), Ui.dp(activity, 10),
                Ui.dp(activity, 18), Ui.dp(activity, 10));
        LinearLayout.LayoutParams allParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        allButton.setLayoutParams(allParams);
        allButton.setOnClickListener(v -> {
            selected.clear();
            for (int i = 0; i < rows.length; i++) {
                renderOptionRow(rows[i], activity, palette, labels.get(i), true, i, rows.length);
            }
        });
        actions.addView(allButton);

        TextView confirm = Ui.text(activity, "确定", 14f, palette.onPrimary, Ui.semibold());
        confirm.setBackground(Ui.pill(activity, palette.primary, 20f));
        confirm.setGravity(Gravity.CENTER);
        confirm.setPadding(Ui.dp(activity, 22), Ui.dp(activity, 10),
                Ui.dp(activity, 22), Ui.dp(activity, 10));
        LinearLayout.LayoutParams confirmParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        confirmParams.leftMargin = Ui.dp(activity, 10);
        actions.addView(confirm, confirmParams);

        final Dialog dialog = baseDialog(activity, palette, root, null);
        confirm.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.onConfirm(new LinkedHashSet<>(selected));
            }
        });
        return dialog;
    }

    /** Empty selection represents the full registry, so every row appears highlighted. */
    private static boolean isHighlighted(Set<Integer> selected, int index) {
        return selected.isEmpty() || selected.contains(index);
    }

    private static LinearLayout sheetRoot(Activity activity, Palette palette) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.shape(activity, palette.surfaceContainer,
                new float[]{SHEET_RADIUS_DP, SHEET_RADIUS_DP, 0f, 0f}));
        root.setPadding(0, Ui.dp(activity, BASE_TOP_DP), 0, Ui.dp(activity, BASE_BOTTOM_DP));
        return root;
    }

    /** Shared bottom-sheet presentation: transparent system bars, dim, animation and gesture inset. */
    static Dialog baseDialog(Activity activity, Palette palette, View root,
                             Dialog.OnDismissListener onDismiss) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        int top = Ui.dp(activity, BASE_TOP_DP);
        int bottom = Ui.dp(activity, BASE_BOTTOM_DP);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            v.setPadding(bars.left, top, bars.right, bottom + bars.bottom);
            return insets;
        });
        dialog.setContentView(root);
        dialog.setCanceledOnTouchOutside(true);
        if (onDismiss != null) {
            dialog.setOnDismissListener(onDismiss);
        }

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setDimAmount(0.55f);
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(R.style.CikoSheetAnimation);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setDecorFitsSystemWindows(false);
        }

        dialog.show();
        if (window != null) {
            // Some OEM dialog themes overwrite the width while adding the window; re-assert it.
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            // The dialog window's DecorView is guaranteed to exist after show(); querying its
            // insets controller earlier throws on a null decor.
            WindowInsetsController controller = window.peekDecorView() == null
                    ? null : window.getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(palette.dark ? 0 : lightBars, lightBars);
            }
        }
        root.requestApplyInsets();
        return dialog;
    }

    /** Caps scrollable content so long lists stay inside the sheet instead of pushing it off screen. */
    static ScrollView cappedScroll(Context context, View content) {
        ScrollView scroll = new CappedScrollView(context,
                Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.6f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(content);
        return scroll;
    }

    static View dragHandle(Context context, Palette palette) {
        View handle = new View(context);
        handle.setBackground(Ui.pill(context, palette.outlineVariant, 2f));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                Ui.dp(context, 36), Ui.dp(context, 4));
        params.gravity = Gravity.CENTER_HORIZONTAL;
        params.topMargin = Ui.dp(context, 2);
        handle.setLayoutParams(params);
        return handle;
    }

    private static View optionRow(Context context, Palette palette, String label, boolean selected,
                                  int index, int total, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(context, 54));
        row.setPaddingRelative(Ui.dp(context, 18), Ui.dp(context, 15),
                Ui.dp(context, 16), Ui.dp(context, 15));
        renderOptionRow(row, context, palette, label, selected, index, total);
        row.setOnClickListener(click);
        return row;
    }

    private static void renderOptionRow(LinearLayout row, Context context, Palette palette,
                                        String label, boolean selected, int index, int total) {
        row.removeAllViews();
        int container = selected ? palette.primaryContainer : palette.surfaceContainerHigh;
        Drawable background = Ui.interactive(context, palette, index, total, container);
        row.setBackground(background);

        TextView text = Ui.text(context, label, 16f,
                selected ? palette.onPrimaryContainer : palette.onSurface,
                selected ? Ui.semibold() : Ui.medium());
        text.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(text);

        if (selected) {
            ImageView check = Ui.icon(context, R.drawable.ic_check, palette.onPrimaryContainer,
                    22f);
            check.setContentDescription(null);
            row.addView(check);
        }
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** Caps the option list so 15 lyric styles stay inside the sheet instead of pushing it off screen. */
    private static final class CappedScrollView extends ScrollView {

        private final int maxHeight;

        CappedScrollView(Context context, int maxHeight) {
            super(context);
            this.maxHeight = Math.max(Resources.getSystem().getDisplayMetrics().heightPixels / 3,
                    maxHeight);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int capped = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, capped);
        }
    }
}
