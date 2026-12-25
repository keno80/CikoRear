package com.ck.cikorear.hook;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Startup-safe fingerprint tests using a pure-Java replica of the real {@code n2.a} bytecode
 * from {@code subscreencenter.apk}: at {@code handleLoadPackage} time the runtime music config
 * ({@code n2.f.c().b}) is still null, so {@code a(String)} cannot reveal the category.
 */
public class WhitelistHookTest {

    @Test
    public void realStartupN2AIsFingerprinted() throws Exception {
        WhitelistHook.MappingCandidate candidate =
                WhitelistHook.fingerprintCandidate(FakeN2A.class);

        assertNotNull(candidate);
        assertSame(FakeN2A.class, candidate.cls);
        assertEquals(FakeN2A.class.getDeclaredMethod("c", String.class), candidate.canUse);
        assertEquals(FakeN2A.class.getDeclaredMethod("a", String.class), candidate.category);
        assertEquals(FakeN2A.class.getDeclaredMethod("b"), candidate.musicPackages);
    }

    @Test
    public void signalAAloneConfirmsIdentity() throws Exception {
        WhitelistHook.MappingCandidate candidate =
                WhitelistHook.fingerprintCandidate(SignalAOnly.class);

        assertNotNull(candidate);
        assertEquals(SignalAOnly.class.getDeclaredMethod("c", String.class), candidate.canUse);
        assertEquals(SignalAOnly.class.getDeclaredMethod("a", String.class), candidate.category);
        assertEquals(SignalAOnly.class.getDeclaredMethod("b"), candidate.musicPackages);
    }

    @Test
    public void signalBAloneConfirmsIdentity() throws Exception {
        WhitelistHook.MappingCandidate candidate =
                WhitelistHook.fingerprintCandidate(SignalBOnly.class);

        assertNotNull(candidate);
        assertEquals(SignalBOnly.class.getDeclaredMethod("c", String.class), candidate.canUse);
        assertEquals(SignalBOnly.class.getDeclaredMethod("a", String.class), candidate.category);
        assertEquals(SignalBOnly.class.getDeclaredMethod("b"), candidate.musicPackages);
    }

    @Test
    public void legacyA2AIsStillSupported() throws Exception {
        WhitelistHook.MappingCandidate candidate =
                WhitelistHook.fingerprintCandidate(FakeLegacyA2A.class);

        assertNotNull(candidate);
        assertEquals(FakeLegacyA2A.class.getDeclaredMethod("c", String.class), candidate.canUse);
        assertEquals(FakeLegacyA2A.class.getDeclaredMethod("a", String.class), candidate.category);
        assertEquals(FakeLegacyA2A.class.getDeclaredMethod("b"), candidate.musicPackages);
    }

    @Test
    public void unrelatedClassesAreRejected() {
        assertNull(WhitelistHook.fingerprintCandidate(null));
        assertNull(WhitelistHook.fingerprintCandidate(String.class));
        assertNull(WhitelistHook.fingerprintCandidate(NoIdentitySignal.class));
        assertNull(WhitelistHook.fingerprintCandidate(NoCanUse.class));
        assertNull(WhitelistHook.fingerprintCandidate(FakeEnumEntriesList.class));
    }

    /** Exact startup replica of {@code n2.a}: static tables in &lt;clinit&gt;, runtime config null. */
    static final class FakeN2A {
        static final Map<String, String> a = new HashMap<>();
        static final Map<String, String[]> b = new HashMap<>();
        static final Map<String, String> c = new HashMap<>();
        static final Map<String, String> runtimeConfig = null; // n2.f.c().b at startup

        static {
            a.put("com.xiaomi.aicr", "movie");
            a.put("com.miui.voiceassist", "memory");
            b.put("com.android.deskclock", new String[]{"alarm", "countdown"});
            b.put("com.miui.personalassistant", new String[]{"travel", "stock"});
            c.put("music", "/data/system/theme_magic/users/$user_id/subscreencenter/"
                    + "smart_assistant/music");
            c.put("movie", "/data/system/theme_magic/users/$user_id/subscreencenter/"
                    + "smart_assistant/movie");
        }

        static String a(String pkg) {
            if (b.containsKey(pkg)) {
                return null;
            }
            return runtimeConfig.get(pkg); // NPE at startup for every non-multi-business pkg
        }

        static Set<String> b() {
            HashSet<String> packages = new HashSet<>();
            for (Map.Entry<String, String> entry : runtimeConfig.entrySet()) {
                if ("music".equals(entry.getValue())) {
                    packages.add(entry.getKey());
                }
            }
            return packages;
        }

        static boolean c(String pkg) {
            if ("unified.music".equals(pkg)) {
                return true;
            }
            return "music".equals(runtimeConfig.get(pkg)); // NPE at startup
        }

        static boolean d(String pkg, String business) {
            return business.equals(a.get(pkg));
        }
    }

    /** Only {@code d(String, String)} (signal A) is available to identify the class. */
    static final class SignalAOnly {
        static final Map<String, String> a = new HashMap<>();

        static {
            a.put("com.xiaomi.aicr", "movie");
        }

        static String a(String pkg) {
            return null; // runtime config not loaded at startup
        }

        static Set<String> b() {
            return new HashSet<>();
        }

        static boolean c(String pkg) {
            return "unified.music".equals(pkg);
        }

        static boolean d(String pkg, String business) {
            return business.equals(a.get(pkg));
        }
    }

    /** Only the static theme path map (signal B) is available to identify the class. */
    static final class SignalBOnly {
        static final Map<String, String> c = new HashMap<>();

        static {
            c.put("music", "/data/system/theme_magic/users/$user_id/subscreencenter/"
                    + "smart_assistant/music");
        }

        static String a(String pkg) {
            return null;
        }

        static Set<String> b() {
            return new HashSet<>();
        }

        static boolean c(String pkg) {
            return "unified.music".equals(pkg);
        }
    }

    /** Older ROM mapping class {@code A2.a}, where {@code a(String)} already returns "music". */
    static final class FakeLegacyA2A {
        static String a(String pkg) {
            return "com.xiaomi.music".equals(pkg) ? "music" : null;
        }

        static Set<String> b() {
            return new HashSet<>();
        }

        static boolean c(String pkg) {
            return "unified.music".equals(pkg);
        }
    }

    /** Passes the canUse guard but has no static identity signal at startup. */
    static final class NoIdentitySignal {
        static final Map<String, String> themePaths = new HashMap<>();

        static {
            themePaths.put("music", "/data/system/theme_magic/smart_assistant/movie");
        }

        static String a(String pkg) {
            return null;
        }

        static Set<String> b() {
            return new HashSet<>();
        }

        static boolean c(String pkg) {
            return "unified.music".equals(pkg);
        }

        static boolean d(String pkg, String business) {
            return false;
        }
    }

    /** Has signals but cannot serve as the canUse guard. */
    static final class NoCanUse {
        static final Map<String, String> a = new HashMap<>();
        static final Map<String, String> c = new HashMap<>();

        static {
            a.put("com.xiaomi.aicr", "movie");
            c.put("music", "/data/system/theme_magic/users/$user_id/subscreencenter/"
                    + "smart_assistant/music");
        }

        static String categoryOf(String pkg) {
            return null;
        }

        static boolean d(String pkg, String business) {
            return business.equals(a.get(pkg));
        }
    }

    /** Kotlin EnumEntriesList-like false positive: permissive boolean method + similar shape. */
    static final class FakeEnumEntriesList {
        static final Map<String, String> entries = new HashMap<>();

        static {
            entries.put("music", "/data/system/theme_magic/smart_assistant/music");
        }

        static String a(String pkg) {
            return pkg;
        }

        static Set<String> b() {
            return new HashSet<>();
        }

        static boolean contains(String pkg) {
            return true; // accepts PROBE_PKG too, so it cannot be canUse
        }
    }
}
