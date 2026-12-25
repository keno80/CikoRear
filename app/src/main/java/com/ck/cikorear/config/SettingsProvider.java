package com.ck.cikorear.config;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

/**
 * Cross-process settings bridge for {@code com.xiaomi.subscreencenter}. The overlay process cannot
 * read this module's private files, so it asks the provider instead; every settings mutation
 * notifies {@link #URI} so the overlay reloads without a restart. Hook status reports use the
 * separate {@link #STATUS_URI} so they never trigger a redundant settings reload.
 */
public final class SettingsProvider extends ContentProvider {

    private static final String TAG = "CikoRear";

    public static final String AUTHORITY = "com.ck.cikorear.settings";
    public static final Uri URI = Uri.parse("content://" + AUTHORITY + "/settings");
    public static final Uri STATUS_URI = Uri.parse("content://" + AUTHORITY + "/status");

    public static final String METHOD_GET = "get";
    public static final String METHOD_CYCLE_STYLE = "cycleStyle";
    public static final String METHOD_REPORT_STATUS = "reportStatus";
    public static final String METHOD_GET_STATUS = "getStatus";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (METHOD_GET_STATUS.equals(method)) {
            return SettingsStore.loadStatus(getContext()).toBundle();
        }
        if (METHOD_REPORT_STATUS.equals(method)) {
            HookStatus status = SettingsStore.loadStatus(getContext()).merge(extras);
            SettingsStore.saveStatus(getContext(), status);
            notifyStatusChanged();
            return status.toBundle();
        }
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

    public void notifyStatusChanged() {
        if (getContext() != null) {
            getContext().getContentResolver().notifyChange(STATUS_URI, null);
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
