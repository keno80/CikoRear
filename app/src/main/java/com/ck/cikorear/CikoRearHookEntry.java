package com.ck.cikorear;

import android.util.Log;

import com.ck.cikorear.hook.MamlRearHook;
import com.ck.cikorear.hook.WhitelistHook;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * LSPosed entry point. Scope is limited to {@code com.xiaomi.subscreencenter}; both hook layers
 * isolate their own failures so a ROM change can never take the host process down.
 */
public class CikoRearHookEntry implements IXposedHookLoadPackage {

    static final String TAG = "CikoRear";
    static final String TARGET_PACKAGE = "com.xiaomi.subscreencenter";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null || !TARGET_PACKAGE.equals(lpparam.packageName)) {
            return;
        }
        Log.i(TAG, "scoped package loaded: " + lpparam.packageName
                + " process=" + lpparam.processName);
        try {
            WhitelistHook.install(lpparam.classLoader);
        } catch (Throwable t) {
            Log.w(TAG, "whitelist hook failed: " + t);
        }
        try {
            MamlRearHook.install(lpparam.classLoader);
        } catch (Throwable t) {
            Log.w(TAG, "rear overlay hook failed: " + t);
        }
        MamlRearHook.markHookLoaded();
    }
}
