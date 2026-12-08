package com.ck.cikorear.hook;

import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Makes {@code com.xiaomi.subscreencenter} accept Ciko as a music provider. Two layers:
 * <ol>
 *   <li>the unobfuscated MAML list {@code MusicController.getMusicPackageList()};</li>
 *   <li>the obfuscated business mapping {@code A2.a}, guarded by a behavioural fingerprint before
 *       any method is touched, so a ROM update cannot turn the hook into a crash.</li>
 * </ol>
 */
public final class WhitelistHook {

    private static final String TAG = "CikoRear";
    public static final String TARGET_PKG = "com.ck.ciko";

    private WhitelistHook() {
    }

    public static void install(ClassLoader classLoader) {
        hookMusicPackageList(classLoader);
        hookMappingLayer(classLoader);
    }

    private static void hookMusicPackageList(ClassLoader classLoader) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists(
                    "com.miui.maml.elements.MusicController", classLoader);
            if (cls == null) {
                Log.w(TAG, "MusicController not found; whitelist layer skipped");
                return;
            }
            Method method = findMethod(cls, "getMusicPackageList");
            if (method == null) {
                Log.w(TAG, "MusicController.getMusicPackageList not found");
                return;
            }
            XposedBridge.hookMethod(method, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    try {
                        Object result = param.getResult();
                        if (!(result instanceof List)) {
                            return;
                        }
                        List<?> list = (List<?>) result;
                        if (list.contains(TARGET_PKG)) {
                            return;
                        }
                        List<Object> patched = new ArrayList<>(list);
                        patched.add(TARGET_PKG);
                        param.setResult(Collections.unmodifiableList(patched));
                        Log.i(TAG, "music package list patched (" + list.size() + " -> "
                                + patched.size() + ")");
                    } catch (Throwable t) {
                        Log.w(TAG, "getMusicPackageList hook failed: " + t);
                    }
                }
            });
            Log.i(TAG, "hooked MusicController.getMusicPackageList");
        } catch (Throwable t) {
            Log.w(TAG, "MusicController hook skipped: " + t);
        }
    }

    private static void hookMappingLayer(ClassLoader classLoader) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists("A2.a", classLoader);
            if (cls == null) {
                Log.w(TAG, "A2.a not found; mapping layer skipped");
                return;
            }
            // Fingerprint first: only patch when this really is the music mapping table.
            Object unified = probe(cls, "c", "unified.music");
            Object xiaomi = probe(cls, "a", "com.xiaomi.music");
            if (!Boolean.TRUE.equals(unified) || !"music".equals(xiaomi)) {
                Log.w(TAG, "A2.a fingerprint mismatch (" + unified + ", " + xiaomi
                        + "); mapping layer skipped");
                return;
            }
            Method canUse = findMethod(cls, "c", String.class);
            if (canUse != null) {
                XposedBridge.hookMethod(canUse, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length > 0
                                    && TARGET_PKG.equals(param.args[0])) {
                                param.setResult(Boolean.TRUE);
                            }
                        } catch (Throwable t) {
                            Log.w(TAG, "A2.a.c hook failed: " + t);
                        }
                    }
                });
            }
            Method category = findMethod(cls, "a", String.class);
            if (category != null) {
                XposedBridge.hookMethod(category, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length > 0
                                    && TARGET_PKG.equals(param.args[0])) {
                                param.setResult("music");
                            }
                        } catch (Throwable t) {
                            Log.w(TAG, "A2.a.a hook failed: " + t);
                        }
                    }
                });
            }
            Log.i(TAG, "hooked A2.a mapping layer");
        } catch (Throwable t) {
            Log.w(TAG, "A2.a hook skipped: " + t);
        }
    }

    /** Calls a String->Object probe method on a static or instantiable class. */
    private static Object probe(Class<?> cls, String name, String argument) {
        try {
            return XposedHelpers.callStaticMethod(cls, name, argument);
        } catch (Throwable ignored) {
            // Not static; try a throwaway instance below.
        }
        try {
            Object instance = XposedHelpers.newInstance(cls);
            return XposedHelpers.callMethod(instance, name, argument);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... parameterTypes) {
        try {
            return cls.getDeclaredMethod(name, parameterTypes);
        } catch (Throwable ignored) {
            // Fall through to a signature-agnostic scan.
        }
        for (Method method : methodsOf(cls)) {
            if (method.getName().equals(name) && method.getParameterTypes().length
                    == parameterTypes.length) {
                return method;
            }
        }
        return null;
    }

    private static List<Method> methodsOf(Class<?> cls) {
        List<Method> methods = new ArrayList<>();
        Class<?> cursor = cls;
        while (cursor != null && cursor != Object.class) {
            // Stop before the framework: only the ROM's own classes are safe to hook by name.
            if (isFramework(cursor)) {
                break;
            }
            try {
                Collections.addAll(methods, cursor.getDeclaredMethods());
            } catch (Throwable ignored) {
                // Keep walking the hierarchy.
            }
            cursor = cursor.getSuperclass();
        }
        return methods;
    }

    private static boolean isFramework(Class<?> cls) {
        String name = cls.getName();
        return name.startsWith("android.") || name.startsWith("androidx.")
                || name.startsWith("java.") || name.startsWith("kotlin.");
    }
}
