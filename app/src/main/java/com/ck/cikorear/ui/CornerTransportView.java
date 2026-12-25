package com.ck.cikorear.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

/**
 * Bottom-end transport cluster shared by the live rear overlay and the settings preview.
 * Collapsed it is a single {@link PlayFabView}; long-pressing it slides out two minimal circular
 * previous/next buttons to its left. No full-screen swipe or double-tap gesture is ever consumed.
 */
public final class CornerTransportView extends LinearLayout {

    private static final int BODY_COLOR = 0x6B10161E;
    private static final int BORDER_COLOR = 0x3DFFFFFF;
    private static final long PRESS_MS = 120L;
    private static final long EXPAND_MS = 180L;
    private static final long COLLAPSE_MS = 160L;
    private static final long AUTO_COLLAPSE_MS = 3500L;
    private static final float GAP_DP = 10f;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final PlayFabView playFab;
    private final MiniButton previousButton;
    private final MiniButton nextButton;
    private final float previousStartX;
    private final float nextStartX;
    private final Runnable autoCollapseRunnable = () -> setExpanded(false, true);

    private Listener listener;
    private boolean expanded;

    public interface Listener {
        void onPlayToggle();

        /** {@code action} is "previous" or "next". */
        void onSkip(String action);

        /** Called on any transport interaction or expansion change so the host can reset auto-hide. */
        void onInteraction();
    }

    public CornerTransportView(Context context, float fabDp, float fabIconDp,
                               float skipDp, float skipIconDp,
                               Drawable playIcon, Drawable pauseIcon,
                               Drawable previousIcon, Drawable nextIcon) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(android.view.Gravity.CENTER_VERTICAL);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

        previousButton = new MiniButton(context, skipIconDp, previousIcon);
        nextButton = new MiniButton(context, skipIconDp, nextIcon);
        playFab = new PlayFabView(context, fabDp, fabIconDp, playIcon, pauseIcon);

        int skipPx = Ui.dp(context, skipDp);
        int gapPx = Ui.dp(context, GAP_DP);
        int fabPx = Ui.dp(context, fabDp);

        addView(previousButton, new LayoutParams(skipPx, skipPx));
        addView(spacer(context, gapPx));
        addView(nextButton, new LayoutParams(skipPx, skipPx));
        addView(spacer(context, gapPx));
        addView(playFab, new LayoutParams(fabPx, fabPx));

        // Both mini buttons start at the main button's centre, then slide left as they fade in.
        nextStartX = Ui.dp(context, fabDp / 2f + GAP_DP + skipDp / 2f);
        previousStartX = nextStartX + Ui.dp(context, GAP_DP + skipDp);
        resetMiniButtons();

        previousButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSkip("previous");
            }
            scheduleAutoCollapse();
            if (listener != null) {
                listener.onInteraction();
            }
        });
        nextButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSkip("next");
            }
            scheduleAutoCollapse();
            if (listener != null) {
                listener.onInteraction();
            }
        });
        playFab.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlayToggle();
            }
            if (listener != null) {
                listener.onInteraction();
            }
        });
        playFab.setOnLongPressListener(this::toggleExpanded);
    }

    private static View spacer(Context context, int widthPx) {
        View spacer = new View(context);
        spacer.setClickable(false);
        spacer.setFocusable(false);
        spacer.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        spacer.setLayoutParams(new LayoutParams(widthPx, 1));
        return spacer;
    }

    public void setListener(Listener value) {
        listener = value;
    }

    public void setPlaying(boolean value) {
        playFab.setPlaying(value);
    }

    public void setProgress(float value) {
        playFab.setProgress(value);
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void toggleExpanded() {
        setExpanded(!expanded, true);
    }

    /** Collapses immediately without animation, e.g. when controls hide or AOD begins. */
    public void collapseImmediate() {
        setExpanded(false, false);
    }

    public void setExpanded(boolean value, boolean animated) {
        if (expanded == value) {
            if (value) {
                scheduleAutoCollapse();
            }
            return;
        }
        expanded = value;
        main.removeCallbacks(autoCollapseRunnable);
        previousButton.animate().cancel();
        nextButton.animate().cancel();
        if (value) {
            showMiniButton(previousButton, previousStartX, animated);
            showMiniButton(nextButton, nextStartX, animated);
            scheduleAutoCollapse();
        } else {
            hideMiniButton(previousButton, previousStartX, animated);
            hideMiniButton(nextButton, nextStartX, animated);
        }
        if (listener != null) {
            listener.onInteraction();
        }
    }

    private void scheduleAutoCollapse() {
        main.removeCallbacks(autoCollapseRunnable);
        if (expanded) {
            main.postDelayed(autoCollapseRunnable, AUTO_COLLAPSE_MS);
        }
    }

    private void resetMiniButtons() {
        for (MiniButton button : new MiniButton[]{previousButton, nextButton}) {
            button.setVisibility(INVISIBLE);
            button.setAlpha(0f);
            button.setScaleX(0.7f);
            button.setScaleY(0.7f);
        }
        previousButton.setTranslationX(previousStartX);
        nextButton.setTranslationX(nextStartX);
    }

    private void showMiniButton(MiniButton button, float startX, boolean animated) {
        button.setVisibility(VISIBLE);
        if (!animated) {
            button.setTranslationX(0f);
            button.setAlpha(1f);
            button.setScaleX(1f);
            button.setScaleY(1f);
            return;
        }
        button.setTranslationX(startX);
        button.setAlpha(0f);
        button.setScaleX(0.7f);
        button.setScaleY(0.7f);
        button.animate().translationX(0f).alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(EXPAND_MS).start();
    }

    private void hideMiniButton(MiniButton button, float startX, boolean animated) {
        if (!animated) {
            button.animate().cancel();
            button.setVisibility(INVISIBLE);
            button.setTranslationX(startX);
            button.setAlpha(0f);
            button.setScaleX(0.7f);
            button.setScaleY(0.7f);
            return;
        }
        button.animate().translationX(startX).alpha(0f).scaleX(0.7f).scaleY(0.7f)
                .setDuration(COLLAPSE_MS).withEndAction(() -> {
                    if (!expanded) {
                        button.setVisibility(INVISIBLE);
                    }
                }).start();
    }

    /** True when a point in this view's local coordinates lands on a visible transport button. */
    public boolean hitTest(float x, float y) {
        return contains(playFab, x, y)
                || contains(nextButton, x, y)
                || contains(previousButton, x, y);
    }

    private static boolean contains(View view, float x, float y) {
        if (view.getVisibility() != VISIBLE || view.getAlpha() < 0.05f) {
            return false;
        }
        float left = view.getLeft() + view.getTranslationX();
        float top = view.getTop() + view.getTranslationY();
        return x >= left && x <= left + view.getWidth()
                && y >= top && y <= top + view.getHeight();
    }

    /** Circular translucent skip button with a 1 dp hairline border and press-scale feedback. */
    private static final class MiniButton extends View {

        private final Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Drawable icon;
        private final int iconHalf;
        private final float borderWidth;
        private ValueAnimator pressAnimator;
        private float pressScale = 1f;

        MiniButton(Context context, float iconDp, Drawable drawable) {
            super(context);
            setClickable(true);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            icon = drawable;
            iconHalf = Math.round(Ui.dp(context, iconDp) / 2f);
            borderWidth = Ui.dp(context, 1f);
            bodyPaint.setStyle(Paint.Style.FILL);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(borderWidth);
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
            float bodyRadius = outer - borderWidth / 2f;
            bodyPaint.setColor(BODY_COLOR);
            canvas.drawCircle(cx, cy, bodyRadius, bodyPaint);
            borderPaint.setColor(BORDER_COLOR);
            canvas.drawCircle(cx, cy, bodyRadius - borderWidth / 2f, borderPaint);

            if (icon != null) {
                canvas.save();
                canvas.translate(cx, cy);
                canvas.scale(pressScale, pressScale);
                icon.setBounds(-iconHalf, -iconHalf, iconHalf, iconHalf);
                icon.draw(canvas);
                canvas.restore();
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                animatePress(0.86f);
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                animatePress(1f);
                performClick();
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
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
}
