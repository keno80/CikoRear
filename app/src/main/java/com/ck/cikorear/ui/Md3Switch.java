package com.ck.cikorear.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.PathInterpolator;

/**
 * MD3E pill switch: the track morphs between {@code surfaceContainerHigh} (with an outline) and
 * {@code primary}, while the knob grows from 16 dp to 24 dp as it slides. Pure Canvas, no drawable
 * state lists, so the colours always follow the active {@link Palette}.
 */
public final class Md3Switch extends View {

    public interface OnCheckedChangeListener {
        void onCheckedChange(boolean checked);
    }

    private static final long ANIMATION_MS = 200L;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Palette palette;
    private final RectF track = new RectF();
    private final RectF outlineRect = new RectF();
    private final float trackWidth;
    private final float trackHeight;
    private final float knobInset;
    private final float knobSmall;
    private final float knobLarge;
    private final float strokeWidth;

    private boolean checked;
    private float fraction;
    private ValueAnimator animator;
    private OnCheckedChangeListener listener;

    public Md3Switch(Context context, Palette palette) {
        super(context);
        this.palette = palette;
        trackWidth = Ui.dp(context, 50);
        trackHeight = Ui.dp(context, 30);
        knobInset = Ui.dp(context, 4);
        knobSmall = Ui.dp(context, 8);
        knobLarge = Ui.dp(context, 11);
        strokeWidth = Ui.dp(context, 1.5f);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
        this.listener = listener;
    }

    public boolean isChecked() {
        return checked;
    }

    /** Applies state without notifying the listener; animated only when asked to. */
    public void setChecked(boolean value, boolean animate) {
        if (checked == value) {
            return;
        }
        checked = value;
        float target = value ? 1f : 0f;
        if (animator != null) {
            animator.cancel();
        }
        if (!animate) {
            fraction = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(fraction, target);
        animator.setDuration(ANIMATION_MS);
        animator.setInterpolator(new PathInterpolator(0.2f, 0f, 0f, 1f));
        animator.addUpdateListener(a -> {
            fraction = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    /** User-driven toggle: animates, then reports the new state exactly once. */
    public void toggleFromUser() {
        setChecked(!checked, true);
        if (listener != null) {
            listener.onCheckedChange(checked);
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(Math.round(trackWidth), Math.round(trackHeight));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float radius = trackHeight / 2f;
        track.set(0f, 0f, trackWidth, trackHeight);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Ui.blend(palette.surfaceContainerHigh, palette.primary, fraction));
        canvas.drawRoundRect(track, radius, radius, paint);

        if (fraction < 1f) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokeWidth);
            paint.setColor(Ui.withAlpha(palette.outline, 1f - fraction));
            float inset = strokeWidth / 2f;
            outlineRect.set(track.left + inset, track.top + inset,
                    track.right - inset, track.bottom - inset);
            canvas.drawRoundRect(outlineRect, radius - inset, radius - inset, paint);
        }

        float knobRadius = knobSmall + (knobLarge - knobSmall) * fraction;
        float left = knobInset + knobRadius;
        float right = trackWidth - knobInset - knobRadius;
        float centerX = left + (right - left) * fraction;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Ui.blend(palette.onSurfaceVariant, palette.onPrimary, fraction));
        canvas.drawCircle(centerX, trackHeight / 2f, knobRadius, paint);
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.Switch");
        info.setCheckable(true);
        info.setChecked(checked);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        super.onDetachedFromWindow();
    }
}
