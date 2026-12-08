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

import java.util.List;

/**
 * Ciko-style rounded bottom sheet used instead of the platform spinner. Top corners are 28 dp, a
 * 36 x 4 dp drag handle sits above the title, options reuse the 22/6 dp segmented-card geometry and
 * the currently selected row carries a {@code primaryContainer} highlight plus a check glyph.
 */
public final class OptionSheet {

    public interface OnPick {
        void onPick(int index);
    }

    private static final float SHEET_RADIUS_DP = 28f;
    private static final float ROW_GAP_DP = 3f;

    private OptionSheet() {
    }

    public static Dialog show(Activity activity, Palette palette, String title, List<String> labels,
                              int selectedIndex, OnPick onPick) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.shape(activity, palette.surfaceContainer,
                new float[]{SHEET_RADIUS_DP, SHEET_RADIUS_DP, 0f, 0f}));
        int baseBottom = Ui.dp(activity, 14);
        root.setPadding(0, Ui.dp(activity, 8), 0, baseBottom);

        root.addView(dragHandle(activity, palette));

        TextView heading = Ui.text(activity, title, 20f, palette.onSurface, Ui.semibold());
        heading.setPaddingRelative(Ui.dp(activity, 24), Ui.dp(activity, 6),
                Ui.dp(activity, 24), Ui.dp(activity, 14));
        root.addView(heading, matchWrap());

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int listPadding = Ui.dp(activity, 20);
        list.setPaddingRelative(listPadding, 0, listPadding, 0);
        for (int i = 0; i < labels.size(); i++) {
            boolean selected = i == selectedIndex;
            final int optionIndex = i;
            View row = optionRow(activity, palette, labels.get(i), selected, i, labels.size(),
                    v -> {
                        dialog.dismiss();
                        onPick.onPick(optionIndex);
                    });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = i == 0 ? 0 : Ui.dp(activity, ROW_GAP_DP);
            list.addView(row, params);
        }

        ScrollView scroll = new CappedScrollView(activity,
                Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.6f));
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            v.setPadding(bars.left, Ui.dp(activity, 8), bars.right, baseBottom + bars.bottom);
            return insets;
        });

        dialog.setContentView(root);
        dialog.setCanceledOnTouchOutside(true);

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

    private static View dragHandle(Context context, Palette palette) {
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
        int container = selected ? palette.primaryContainer : palette.surfaceContainerHigh;
        Drawable background = Ui.interactive(context, palette, index, total, container);
        row.setBackground(background);
        row.setOnClickListener(click);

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
        return row;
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
