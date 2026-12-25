package com.ck.cikorear.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

/**
 * Minimal circular play/pause button with a hairline progress ring along its outer edge.
 * Icons are passed in as {@link Drawable}s so the in-process overlay can load them from the
 * module context instead of the host's unrelated {@code R.drawable} table.
 */
public final class PlayFabView extends View {

    private static final int BODY_COLOR = 0x6B10161E;
    private static final int BORDER_COLOR = 0x3DFFFFFF;
    private static final int TRACK_COLOR = 0x24FFFFFF;
    private static final int PROGRESS_COLOR = 0xD9FFFFFF;
    private static final long PRESS_MS = 120L;
    private static final long LONG_PRESS_MS = 300L;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private final Drawable playIcon;
    private final Drawable pauseIcon;
    private final float iconSize;
    private final float ringWidth;
    private final float borderWidth;

    private ValueAnimator pressAnimator;
    private float pressScale = 1f;
    private boolean playing;
    /** Negative means no valid duration; only the soft base ring is drawn. */
    private float progress = -1f;
    private Runnable longPressRunnable;
    private boolean longPressed;
    private OnLongPressListener longPressListener;

    public interface OnLongPressListener {
        void onLongPress();
    }

    public PlayFabView(Context context, float diameterDp, float iconDp,
                       Drawable playIcon, Drawable pauseIcon) {
        super(context);
        setClickable(true);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        this.playIcon = playIcon;
        this.pauseIcon = pauseIcon;
        this.iconSize = Ui.dp(context, iconDp);
        this.ringWidth = Ui.dp(context, 2f);
        this.borderWidth = Ui.dp(context, 1f);

        bodyPaint.setStyle(Paint.Style.FILL);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderWidth);
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(ringWidth);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(ringWidth);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setPlaying(boolean value) {
        if (playing != value) {
            playing = value;
            invalidate();
        }
    }

    /** Pass a negative value when the media duration is unknown. */
    public void setProgress(float value) {
        float clamped = value < 0f ? -1f : Math.max(0f, Math.min(1f, value));
        if (Math.abs(clamped - progress) > 0.001f) {
            progress = clamped;
            invalidate();
        }
    }

    public void setOnLongPressListener(OnLongPressListener listener) {
        longPressListener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float outer = Math.min(getWidth(), getHeight()) / 2f;
        if (outer <= 0f) {
            return;
        }
        float ringRadius = outer - ringWidth / 2f - 0.5f;
        float bodyRadius = ringRadius - ringWidth / 2f - borderWidth / 2f;
        if (bodyRadius <= 0f) {
            return;
        }

        bodyPaint.setColor(BODY_COLOR);
        canvas.drawCircle(cx, cy, bodyRadius, bodyPaint);
        borderPaint.setColor(BORDER_COLOR);
        canvas.drawCircle(cx, cy, bodyRadius - borderWidth / 2f, borderPaint);

        arcBounds.set(cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius);
        trackPaint.setColor(TRACK_COLOR);
        canvas.drawArc(arcBounds, -90f, 360f, false, trackPaint);
        if (progress > 0f) {
            progressPaint.setColor(PROGRESS_COLOR);
            canvas.drawArc(arcBounds, -90f, 360f * progress, false, progressPaint);
        }

        Drawable icon = playing ? pauseIcon : playIcon;
        if (icon != null) {
            int half = Math.round(iconSize / 2f);
            canvas.save();
            canvas.translate(cx, cy);
            canvas.scale(pressScale, pressScale);
            icon.setBounds(-half, -half, half, half);
            icon.draw(canvas);
            canvas.restore();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            longPressed = false;
            main.removeCallbacks(longPressRunnable);
            longPressRunnable = () -> {
                longPressed = true;
                try {
                    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                } catch (Throwable ignored) {
                    // Haptics are optional.
                }
                if (longPressListener != null) {
                    longPressListener.onLongPress();
                }
            };
            main.postDelayed(longPressRunnable, LONG_PRESS_MS);
            animatePress(0.86f);
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            main.removeCallbacks(longPressRunnable);
            animatePress(1f);
            // A long press expands the skip buttons and must never fire play/pause.
            if (!longPressed) {
                performClick();
            }
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            main.removeCallbacks(longPressRunnable);
            animatePress(1f);
            return true;
        }
        return super.onTouchEvent(event);
    }

    private void animatePress(float target) {
        if (pressAnimator != null) {
            pressAnimator.cancel();
        }
        pressAnimator = ValueAnimator.ofFloat(pressScale, target);
        pressAnimator.setDuration(PRESS_MS);
        pressAnimator.addUpdateListener(animation -> {
            pressScale = (Float) animation.getAnimatedValue();
            invalidate();
        });
        pressAnimator.start();
    }
}
