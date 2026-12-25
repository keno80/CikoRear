package com.ck.cikorear.hook;

import android.util.Log;

import dalvik.system.BaseDexClassLoader;
import dalvik.system.PathClassLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Makes {@code com.xiaomi.subscreencenter} accept Ciko as a music provider. Two layers:
 * <ol>
 *   <li>the unobfuscated MAML list {@code MusicController.getMusicPackageList()};</li>
 *   <li>the obfuscated business mapping, guarded by a behavioural fingerprint before any method is
 *       touched: fast candidates ({@code n2.a}, {@code A2.a}) with a conservative DEX scan as
 *       fallback when the ROM obfuscation name moves again.</li>
 * </ol>
 */
public final class WhitelistHook {

    private static final String TAG = "CikoRear";
    public static final String TARGET_PKG = "com.ck.ciko";
    private static final String[] FAST_CANDIDATES = {"n2.a", "A2.a"};
    private static final String UNIFIED_MUSIC = "unified.music";
    private static final String PROBE_PKG = "com.ck.ciko.probe";
    private static final String XIAOMI_MUSIC = "com.xiaomi.music";
    private static final String CATEGORY_MUSIC = "music";

    private static volatile boolean whitelistHooked;
    private static volatile boolean mappingHooked;
    private static volatile String mappingClassName = "";
    private static volatile String lastError = "";

    private WhitelistHook() {
    }

    public static boolean isWhitelistHooked() {
        return whitelistHooked;
    }

    public static boolean isMappingHooked() {
        return mappingHooked;
    }

    public static String getMappingClassName() {
        return mappingClassName;
    }

    public static String getLastError() {
        return lastError;
    }

    public static void install(ClassLoader classLoader) {
        whitelistHooked = false;
        mappingHooked = false;
        mappingClassName = "";
        lastError = "";
        XposedRuntime.hookMusicPackageList(classLoader);
        hookMappingLayer(classLoader);
    }

    private static void recordError(String message) {
        lastError = message == null ? "" : message;
    }

    private static void hookMappingLayer(ClassLoader classLoader) {
        MappingCandidate found = null;
        for (String candidate : FAST_CANDIDATES) {
            found = XposedRuntime.findCandidate(candidate, classLoader);
            if (found != null) {
                break;
            }
        }
        if (found == null) {
            Log.w(TAG, "fast mapping candidates not found; scanning short obfuscated classes");
            found = XposedRuntime.scanMappingClass(classLoader);
        }
        if (found == null) {
            Log.w(TAG, "mapping layer skipped: no fingerprinted class found");
            if (lastError.isEmpty()) {
                recordError("mapping class not found");
            }
            return;
        }
        try {
            boolean canUseOk = XposedRuntime.hookMappingMethod(
                    found.cls, found.canUse, Boolean.TRUE, "canUse");
            boolean categoryOk = XposedRuntime.hookMappingMethod(
                    found.cls, found.category, CATEGORY_MUSIC, "category");
            if (found.musicPackages != null) {
                XposedRuntime.hookMusicPackages(found.cls, found.musicPackages);
            }
            if (canUseOk && categoryOk) {
                mappingHooked = true;
                mappingClassName = found.cls.getName();
                // Clear any stale error from an earlier candidate that did not match.
                recordError("");
                Log.i(TAG, "hooked " + found.cls.getName() + " mapping layer");
            } else {
                recordError("mapping method hook failed on " + found.cls.getName());
            }
        } catch (Throwable t) {
            Log.w(TAG, "mapping hook skipped: " + t);
            recordError("mapping hook failed: " + t);
        }
    }

    /** Package depth <= 2, simple + qualified name <= 10 chars, no framework/library packages. */
    private static boolean isShortObfuscatedName(String name) {
        if (name == null || name.isEmpty() || name.length() > 10) {
            return false;
        }
        int dots = 0;
        for (int i = 0; i < name.length(); i++) {
            if (name.charAt(i) == '.') {
                dots++;
            }
        }
        if (dots > 2) {
            return false;
        }
        return !isFrameworkName(name) && !name.startsWith("com.android.")
                && !name.startsWith("de.robv.") && !name.startsWith("com.ck.");
    }

    /** Package-visible for unit tests; unchanged hook logic is driven by the returned methods. */
    static MappingCandidate fingerprintCandidate(Class<?> cls) {
        if (cls == null || isFramework(cls)) {
            return null;
        }
        Method canUse = findCanUse(cls);
        if (canUse == null) {
            return null;
        }
        // At startup n2.f.c().b is still empty, so n2.a.a(String) returns null for every input.
        // Class identity must come from static members that are already initialised in <clinit>.
        Method legacyCategory = findLegacyMusicCategory(cls);
        if (!hasStartupBusinessCheck(cls) && !hasStaticThemePathMap(cls)
                && legacyCategory == null) {
            return null;
        }
        Method category = legacyCategory != null ? legacyCategory : findStaticStringCategory(cls);
        if (category == null) {
            return null;
        }
        return new MappingCandidate(cls, canUse, category, findMusicPackages(cls));
    }

    /** The canUse guard, e.g. {@code n2.a.c(String)} with its "unified.music" shortcut. */
    private static Method findCanUse(Class<?> cls) {
        for (Method method : methodsOf(cls)) {
            Class<?>[] params = method.getParameterTypes();
            Class<?> returnType = method.getReturnType();
            if (params.length != 1 || params[0] != String.class
                    || (returnType != boolean.class && returnType != Boolean.class)) {
                continue;
            }
            if (Boolean.TRUE.equals(probeMethod(cls, method, UNIFIED_MUSIC))
                    && !Boolean.TRUE.equals(probeMethod(cls, method, PROBE_PKG))) {
                return method;
            }
        }
        return null;
    }

    /** Signal A: static business table check, e.g. {@code n2.a.d(String, String)}. */
    private static boolean hasStartupBusinessCheck(Class<?> cls) {
        for (Method method : methodsOf(cls)) {
            Class<?>[] params = method.getParameterTypes();
            Class<?> returnType = method.getReturnType();
            if (params.length != 2 || params[0] != String.class || params[1] != String.class
                    || (returnType != boolean.class && returnType != Boolean.class)) {
                continue;
            }
            if (Boolean.TRUE.equals(probeMethod2(cls, method, "com.xiaomi.aicr", "movie"))
                    && Boolean.FALSE.equals(
                            probeMethod2(cls, method, "com.xiaomi.aicr", PROBE_PKG))) {
                return true;
            }
        }
        return false;
    }

    /** Signal B: static theme path table, e.g. {@code n2.a.c} with "music" -> ".../smart_assistant/music". */
    private static boolean hasStaticThemePathMap(Class<?> cls) {
        for (Field field : fieldsOf(cls)) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !Map.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                field.setAccessible(true);
                Object value = field.get(null);
                if (!(value instanceof Map<?, ?>)) {
                    continue;
                }
                Object path = ((Map<?, ?>) value).get(CATEGORY_MUSIC);
                if (path instanceof String && ((String) path).endsWith("/smart_assistant/music")) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Skip unreadable or side-effecting fields.
            }
        }
        return false;
    }

    /** Signal C: legacy {@code A2.a.a(String)} that maps "com.xiaomi.music" to "music". */
    private static Method findLegacyMusicCategory(Class<?> cls) {
        for (Method method : methodsOf(cls)) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 1 && params[0] == String.class
                    && method.getReturnType() == String.class
                    && CATEGORY_MUSIC.equals(probeMethod(cls, method, XIAOMI_MUSIC))) {
                return method;
            }
        }
        return null;
    }

    /** Unique static {@code (String) -> String} category method, preferring the obfuscated "a". */
    private static Method findStaticStringCategory(Class<?> cls) {
        List<Method> matches = new ArrayList<>();
        for (Method method : methodsOf(cls)) {
            Class<?>[] params = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) && params.length == 1
                    && params[0] == String.class && method.getReturnType() == String.class) {
                if ("a".equals(method.getName())) {
                    return method;
                }
                matches.add(method);
            }
        }
        return matches.size() == 1 ? matches.get(0) : null;
    }

    private static List<Field> fieldsOf(Class<?> cls) {
        List<Field> fields = new ArrayList<>();
        Class<?> cursor = cls;
        while (cursor != null && cursor != Object.class) {
            if (isFramework(cursor)) {
                break;
            }
            try {
                Collections.addAll(fields, cursor.getDeclaredFields());
            } catch (Throwable ignored) {
                // Keep walking the hierarchy.
            }
            cursor = cursor.getSuperclass();
        }
        return fields;
    }

    /** Optional static no-arg Set factory, e.g. {@code n2.a.b()} consumed by MusicController. */
    private static Method findMusicPackages(Class<?> cls) {
        for (Method method : methodsOf(cls)) {
            if (method.getParameterTypes().length == 0
                    && Modifier.isStatic(method.getModifiers())
                    && Set.class.isAssignableFrom(method.getReturnType())) {
                return method;
            }
        }
        return null;
    }

    private static Object probeMethod(Class<?> cls, Method method, String argument) {
        try {
            method.setAccessible(true);
            Object instance = Modifier.isStatic(method.getModifiers())
                    ? null : XposedRuntime.newInstance(cls);
            return method.invoke(instance, argument);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object probeMethod2(Class<?> cls, Method method, String first, String second) {
        try {
            method.setAccessible(true);
            Object instance = Modifier.isStatic(method.getModifiers())
                    ? null : XposedRuntime.newInstance(cls);
            return method.invoke(instance, first, second);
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
        return isFrameworkName(cls.getName());
    }

    private static boolean isFrameworkName(String name) {
        return name.startsWith("android.") || name.startsWith("androidx.")
                || name.startsWith("java.") || name.startsWith("javax.")
                || name.startsWith("kotlin.") || name.startsWith("kotlinx.")
                || name.startsWith("dalvik.");
    }

    /**
     * Isolates every direct reference to the compile-only Xposed API in a separate class so the
     * pure-Java fingerprint above can be exercised by local unit tests without the Xposed runtime.
     */
    static final class XposedRuntime {
        private XposedRuntime() {
        }

        static Object newInstance(Class<?> cls) {
            return XposedHelpers.newInstance(cls);
        }

        static MappingCandidate findCandidate(String name, ClassLoader loader) {
            try {
                Class<?> cls = XposedHelpers.findClassIfExists(name, loader);
                return fingerprintCandidate(cls);
            } catch (Throwable ignored) {
                // Any single unloadable or side-effecting class is skipped.
                return null;
            }
        }

        private static void hookMusicPackageList(ClassLoader classLoader) {
            try {
                Class<?> cls = XposedHelpers.findClassIfExists(
                        "com.miui.maml.elements.MusicController", classLoader);
                if (cls == null) {
                    Log.w(TAG, "MusicController not found; whitelist layer skipped");
                    recordError("MusicController not found");
                    return;
                }
                Method method = findMethod(cls, "getMusicPackageList");
                if (method == null) {
                    Log.w(TAG, "MusicController.getMusicPackageList not found");
                    recordError("MusicController.getMusicPackageList not found");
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
                whitelistHooked = true;
                Log.i(TAG, "hooked MusicController.getMusicPackageList");
            } catch (Throwable t) {
                Log.w(TAG, "MusicController hook skipped: " + t);
                recordError("MusicController hook failed: " + t);
            }
        }

        private static boolean hookMappingMethod(Class<?> cls, Method method, Object replacement,
                                                 String role) {
            try {
                XposedBridge.hookMethod(method, new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        try {
                            if (param.args != null && param.args.length > 0
                                    && TARGET_PKG.equals(param.args[0])) {
                                param.setResult(replacement);
                            }
                        } catch (Throwable t) {
                            Log.w(TAG, cls.getName() + "." + role + " hook failed: " + t);
                        }
                    }
                });
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "hook " + cls.getName() + "." + method.getName() + " failed: " + t);
                return false;
            }
        }

        private static boolean hookMusicPackages(Class<?> cls, Method method) {
            try {
                XposedBridge.hookMethod(method, new XC_MethodHook() {
                    @Override
                    @SuppressWarnings("unchecked")
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            Object result = param.getResult();
                            if (!(result instanceof Set)) {
                                return;
                            }
                            Set<?> packages = (Set<?>) result;
                            if (packages.contains(TARGET_PKG)) {
                                return;
                            }
                            int before = packages.size();
                            Set<Object> patched;
                            try {
                                Set<Object> mutable = (Set<Object>) packages;
                                mutable.add(TARGET_PKG);
                                patched = mutable;
                            } catch (UnsupportedOperationException immutable) {
                                patched = new HashSet<>(packages);
                                patched.add(TARGET_PKG);
                            }
                            param.setResult(patched);
                            Log.i(TAG, "musicPackages patched (" + before + " -> "
                                    + patched.size() + ")");
                        } catch (Throwable t) {
                            Log.w(TAG, cls.getName() + "." + method.getName() + " hook failed: " + t);
                        }
                    }
                });
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "hook " + cls.getName() + "." + method.getName() + " failed: " + t);
                return false;
            }
        }

        /**
         * Conservative fallback for ROMs where the mapping class was renamed: walks the host dex
         * elements and only probes short obfuscated classes that match the exact music-mapping
         * fingerprint. Every reflective step is isolated so a ROM change cannot crash the host.
         */
        private static MappingCandidate scanMappingClass(ClassLoader classLoader) {
            ClassLoader loader = classLoader != null
                    ? classLoader : WhitelistHook.class.getClassLoader();
            if (!(loader instanceof BaseDexClassLoader)
                    && !(loader instanceof PathClassLoader)) {
                return null;
            }
            Set<String> checked = new HashSet<>();
            try {
                Object pathList = XposedHelpers.getObjectField(loader, "pathList");
                if (pathList == null) {
                    return null;
                }
                Object[] elements = (Object[]) XposedHelpers.getObjectField(pathList, "dexElements");
                if (elements == null) {
                    return null;
                }
                for (Object element : elements) {
                    if (element == null) {
                        continue;
                    }
                    try {
                        Object dexFile = XposedHelpers.getObjectField(element, "dexFile");
                        if (dexFile == null) {
                            continue;
                        }
                        Object entries = XposedHelpers.callMethod(dexFile, "entries");
                        if (!(entries instanceof Enumeration)) {
                            continue;
                        }
                        Enumeration<?> names = (Enumeration<?>) entries;
                        while (names.hasMoreElements()) {
                            Object name = names.nextElement();
                            if (!(name instanceof String) || !checked.add((String) name)) {
                                continue;
                            }
                            if (!isShortObfuscatedName((String) name)) {
                                continue;
                            }
                            MappingCandidate candidate = findCandidate((String) name, loader);
                            if (candidate != null) {
                                return candidate;
                            }
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "dex element scan skipped: " + t);
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "mapping class scan failed: " + t);
                if (lastError.isEmpty()) {
                    recordError("dex scan failed: " + t);
                }
            }
            return null;
        }
    }

    static final class MappingCandidate {
        final Class<?> cls;
        final Method canUse;
        final Method category;
        final Method musicPackages;

        MappingCandidate(Class<?> cls, Method canUse, Method category, Method musicPackages) {
            this.cls = cls;
            this.canUse = canUse;
            this.category = category;
            this.musicPackages = musicPackages;
        }
    }
}
