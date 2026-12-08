package com.ck.cikorear.config;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

/**
 * Cross-process settings bridge for {@code com.xiaomi.subscreencenter}. The overlay process cannot
 * read this module's private files, so it asks the provider instead; every mutation notifies
 * {@link #URI} so the overlay reloads without a restart.
 */
public final class SettingsProvider extends ContentProvider {

    private static final String TAG = "CikoRear";

    public static final String AUTHORITY = "com.ck.cikorear.settings";
    public static final Uri URI = Uri.parse("content://" + AUTHORITY + "/settings");

    public static final String METHOD_GET = "get";
    public static final String METHOD_CYCLE_STYLE = "cycleStyle";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        RearSettings settings = SettingsStore.load(getContext());
        if (METHOD_CYCLE_STYLE.equals(method)) {
            settings = settings.withStyle(settings.nextStyle());
            SettingsStore.save(getContext(), settings);
            notifySettingsChanged();
            Log.i(TAG, "cycleStyle -> " + settings.style);
        }
        return settings.toBundle();
    }

    public void notifySettingsChanged() {
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(URI, null);
        }
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
                        String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
