package com.ck.cikorear.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.TextView;

/** Small drawing/typography helpers shared by the settings page and its bottom sheets. */
public final class Ui {

    public static final float GROUP_RADIUS_DP = 22f;
    public static final float INNER_RADIUS_DP = 6f;

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static Typeface semibold() {
        return Typeface.create("sans-serif-medium", Typeface.NORMAL);
    }

    public static Typeface medium() {
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static Typeface bold() {
        return Typeface.create("sans-serif", Typeface.BOLD);
    }

    /** GradientDrawable with per-corner radii in the order top-left, top-right, bottom-right, bottom-left. */
    public static GradientDrawable shape(Context context, int color, float[] radiiDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        float[] radii = new float[8];
        for (int i = 0; i < 8; i += 2) {
            radii[i] = dp(context, radiiDp[i / 2]);
            radii[i + 1] = radii[i];
        }
        drawable.setCornerRadii(radii);
        return drawable;
    }

    public static GradientDrawable pill(Context context, int color, float radiusDp) {
        return shape(context, color, new float[]{radiusDp, radiusDp, radiusDp, radiusDp});
    }

    /**
     * Ciko's {@code segmentedItemShape}: a group's first and last rows keep the 22 dp outer
     * corners, every other corner drops to 6 dp, so stacked rows read as one expressive block.
     */
    public static float[] segmentRadii(int index, int total) {
        float large = GROUP_RADIUS_DP;
        float small = INNER_RADIUS_DP;
        if (total <= 1) {
            return new float[]{large, large, large, large};
        }
        if (index <= 0) {
            return new float[]{large, large, small, small};
        }
        if (index >= total - 1) {
            return new float[]{small, small, large, large};
        }
        return new float[]{small, small, small, small};
    }

    public static Drawable segment(Context context, Palette palette, int index, int total,
                                   int color) {
        return shape(context, color, segmentRadii(index, total));
    }

    /** Rounded surface with an MD3E state ripple clipped to the same outline. */
    public static Drawable interactive(Context context, Palette palette, int index, int total,
                                       int color) {
        Drawable content = segment(context, palette, index, total, color);
        Drawable mask = segment(context, palette, index, total, Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(palette.primary, 0.16f)),
                content, mask);
    }

    public static ImageView icon(Context context, int resId, int tint, float sizeDp) {
        ImageView view = new ImageView(context);
        view.setImageResource(resId);
        view.setImageTintList(ColorStateList.valueOf(tint));
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                dp(context, sizeDp), dp(context, sizeDp)));
        return view;
    }

    public static TextView text(Context context, CharSequence value, float sizeSp, int color,
                                Typeface typeface) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        if (typeface != null) {
            view.setTypeface(typeface);
        }
        view.setIncludeFontPadding(false);
        return view;
    }

    public static TextView badge(Context context, Palette palette, float sizeSp) {
        TextView view = text(context, "", sizeSp, palette.primary, medium());
        view.setBackground(pill(context, palette.surfaceContainerHigh, 10f));
        view.setGravity(Gravity.CENTER);
        view.setPaddingRelative(dp(context, 9), dp(context, 3), dp(context, 9), dp(context, 3));
        view.setFontFeatureSettings("tnum");
        return view;
    }

    public static int withAlpha(int color, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        return (color & 0x00FFFFFF) | (a << 24);
    }

    public static int blend(int from, int to, float t) {
        float f = Math.max(0f, Math.min(1f, t));
        int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * f);
        int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * f);
        int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * f);
        int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f);
        return Color.argb(a, r, g, b);
    }
}
