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

    private SettingsStore() {
    }

    public static synchronized RearSettings load(Context context) {
        if (context == null) {
            return RearSettings.defaults();
        }
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.isFile()) {
            return RearSettings.defaults();
        }
        try (InputStream in = new FileInputStream(file)) {
            String text = readAll(in);
            if (text.isEmpty()) {
                return RearSettings.defaults();
            }
            return RearSettings.fromJson(new JSONObject(text));
        } catch (Throwable t) {
            Log.w(TAG, "settings load failed: " + t);
            return RearSettings.defaults();
        }
    }

    public static synchronized void save(Context context, RearSettings settings) {
        if (context == null || settings == null) {
            return;
        }
        File target = new File(context.getFilesDir(), FILE_NAME);
        File temp = new File(target.getPath() + ".tmp");
        try {
            try (FileOutputStream out = new FileOutputStream(temp)) {
                out.write(settings.toJson().toString().getBytes("UTF-8"));
                out.flush();
                out.getFD().sync();
            }
            if (!temp.renameTo(target)) {
                // renameTo is atomic on the same filesystem; fall back to a plain overwrite.
                try (FileOutputStream out = new FileOutputStream(target)) {
                    out.write(settings.toJson().toString().getBytes("UTF-8"));
                }
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        } catch (Throwable t) {
            Log.w(TAG, "settings save failed: " + t);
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
