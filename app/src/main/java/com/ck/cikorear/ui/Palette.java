package com.ck.cikorear.ui;

import android.content.Context;
import android.content.res.Configuration;

/**
 * The Ciko MD3E palette, mirrored from {@code CikoTheme.kt} so the settings page reads like the
 * app that owns the rear-screen card. Resolved once per activity; every colour is explicit, the
 * framework theme only provides the window.
 */
public final class Palette {

    public final boolean dark;
    public final int background;
    public final int surfaceContainer;
    public final int surfaceContainerHigh;
    public final int primary;
    public final int onPrimary;
    public final int primaryContainer;
    public final int onPrimaryContainer;
    public final int onSurface;
    public final int onSurfaceVariant;
    public final int outline;
    public final int outlineVariant;

    private Palette(boolean dark, int background, int surfaceContainer, int surfaceContainerHigh,
                    int primary, int onPrimary, int primaryContainer, int onPrimaryContainer,
                    int onSurface, int onSurfaceVariant, int outline, int outlineVariant) {
        this.dark = dark;
        this.background = background;
        this.surfaceContainer = surfaceContainer;
        this.surfaceContainerHigh = surfaceContainerHigh;
        this.primary = primary;
        this.onPrimary = onPrimary;
        this.primaryContainer = primaryContainer;
        this.onPrimaryContainer = onPrimaryContainer;
        this.onSurface = onSurface;
        this.onSurfaceVariant = onSurfaceVariant;
        this.outline = outline;
        this.outlineVariant = outlineVariant;
    }

    public static Palette of(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        boolean dark = (configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        return dark ? dark() : light();
    }

    public static Palette dark() {
        return new Palette(true,
                0xFF0E1312, // background
                0xFF171E1C, // surfaceContainer
                0xFF212A28, // surfaceContainerHigh
                0xFF8CD3BE, // primary
                0xFF08372D, // onPrimary
                0xFF1B4D42, // primaryContainer
                0xFFCCF2E6, // onPrimaryContainer
                0xFFE6ECEA, // onSurface
                0xFF9AA8A4, // onSurfaceVariant
                0xFF8E9B97, // outline
                0xFF2E3A37); // outlineVariant
    }

    public static Palette light() {
        return new Palette(false,
                0xFFF4F8F6, // background
                0xFFE8F0ED, // surfaceContainer
                0xFFDCE6E2, // surfaceContainerHigh
                0xFF2E6B5E, // primary
                0xFFFFFFFF, // onPrimary
                0xFFB7EBD9, // primaryContainer
                0xFF0A372D, // onPrimaryContainer
                0xFF161D1B, // onSurface
                0xFF52605C, // onSurfaceVariant
                0xFF7A8A85, // outline
                0xFFC5D2CE); // outlineVariant
    }
}
