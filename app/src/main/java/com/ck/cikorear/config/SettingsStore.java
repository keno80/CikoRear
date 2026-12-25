package com.ck.cikorear.config;

import android.content.Context;
import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * File-backed settings persistence. A plain JSON file is used instead of SharedPreferences on
 * purpose: the provider and the settings page live in different processes, and SharedPreferences
 * caches per process, which would serve stale values to the overlay.
 */
public final class SettingsStore {

    private static final String TAG = "CikoRear";
    private static final String FILE_NAME = "rear_settings.json";
    private static final String STATUS_FILE_NAME = "hook_status.json";

    private SettingsStore() {
    }

    public static synchronized RearSettings load(Context context) {
        JSONObject json = readJson(context, FILE_NAME);
        if (json == null) {
            return RearSettings.defaults();
        }
        try {
            return RearSettings.fromJson(json);
        } catch (Throwable t) {
            Log.w(TAG, "settings load failed: " + t);
            return RearSettings.defaults();
        }
    }

    public static synchronized void save(Context context, RearSettings settings) {
        if (settings == null) {
            return;
        }
        writeJson(context, FILE_NAME, settings.toJson().toString());
    }

    public static synchronized HookStatus loadStatus(Context context) {
        JSONObject json = readJson(context, STATUS_FILE_NAME);
        if (json == null) {
            return HookStatus.empty();
        }
        try {
            return HookStatus.fromJson(json);
        } catch (Throwable t) {
            Log.w(TAG, "hook status load failed: " + t);
            return HookStatus.empty();
        }
    }

    public static synchronized void saveStatus(Context context, HookStatus status) {
        if (status == null) {
            return;
        }
        writeJson(context, STATUS_FILE_NAME, status.toJson().toString());
    }

    private static JSONObject readJson(Context context, String fileName) {
        if (context == null) {
            return null;
        }
        File file = new File(context.getFilesDir(), fileName);
        if (!file.isFile()) {
            return null;
        }
        try (InputStream in = new FileInputStream(file)) {
            String text = readAll(in);
            return text.isEmpty() ? null : new JSONObject(text);
        } catch (Throwable t) {
            Log.w(TAG, fileName + " load failed: " + t);
            return null;
        }
    }

    private static void writeJson(Context context, String fileName, String text) {
        if (context == null) {
            return;
        }
        File target = new File(context.getFilesDir(), fileName);
        File temp = new File(target.getPath() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(text.getBytes("UTF-8"));
                out.flush();
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) {
                // renameTo is atomic on the same filesystem; fall back to a plain overwrite.
                try (FileOutputStream out = new FileOutputStream(target)) {
                    out.write(text.getBytes("UTF-8"));
                }
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        } catch (Throwable t) {
            Log.w(TAG, fileName + " save failed: " + t);
        }
    }

    private static String readAll(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
        return out.toString("UTF-8");
    }
}
