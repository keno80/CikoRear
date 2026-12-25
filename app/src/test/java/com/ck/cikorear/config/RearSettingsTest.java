package com.ck.cikorear.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Sanitization, serialization and cycle-pool tests for the rear-screen configuration model. */
public class RearSettingsTest {

    @Test
    public void customImageBackgroundIsRemovedAndFallsBack() throws Exception {
        assertEquals(5, RearSettings.BACKGROUNDS.size());
        assertFalse(RearSettings.BACKGROUNDS.contains("url"));
        assertFalse(RearSettings.backgroundLabel("url").equals("自定义图"));

        RearSettings fromJson = RearSettings.fromJson(new JSONObject()
                .put("background", "url"));
        assertEquals(RearSettings.DEFAULT_BACKGROUND, fromJson.background);

        RearSettings fromUnknown = RearSettings.fromJson(new JSONObject()
                .put("background", "nonexistent"));
        assertEquals(RearSettings.DEFAULT_BACKGROUND, fromUnknown.background);

        RearSettings withRemoved = RearSettings.defaults().withBackground("url");
        assertEquals(RearSettings.DEFAULT_BACKGROUND, withRemoved.background);
    }

    @Test
    public void newBooleanFlagsUseExpectedDefaultsAndRoundTrip() throws Exception {
        RearSettings defaults = RearSettings.defaults();
        assertFalse(defaults.reducedMotion);
        assertFalse(defaults.autoHideControls);
        assertEquals("{}", defaults.tuningsJson);
        assertTrue(defaults.cycleStyles.isEmpty());

        RearSettings roundTrip = RearSettings.fromJson(defaults.toJson());
        assertFalse(roundTrip.reducedMotion);
        assertFalse(roundTrip.autoHideControls);

        RearSettings changed = defaults.withReducedMotion(true).withAutoHideControls(true);
        JSONObject json = changed.toJson();
        assertTrue(json.getBoolean("reducedMotion"));
        assertTrue(json.getBoolean("autoHideControls"));

        RearSettings restored = RearSettings.fromJson(json);
        assertTrue(restored.reducedMotion);
        assertTrue(restored.autoHideControls);

        // Missing keys in an older settings file keep the defaults.
        RearSettings legacy = RearSettings.fromJson(new JSONObject().put("style", "fume"));
        assertEquals("fume", legacy.style);
        assertFalse(legacy.reducedMotion);
        assertFalse(legacy.autoHideControls);
        assertEquals("{}", legacy.tuningsJson);
        assertTrue(legacy.cycleStyles.isEmpty());
    }

    @Test
    public void tuningsJsonKeepsOnlyStyleKeyedObjects() throws Exception {
        String dirty = "{"
                + "\"classic\":{\"speed\":1.2},"
                + "\"hanabi\":{\"density\":0.8},"
                + "\"unknown\":{\"x\":1},"
                + "\"fume\":\"not-an-object\","
                + "\"still\":null"
                + "}";
        RearSettings settings = RearSettings.defaults().withTuningsJson(dirty);

        JSONObject tunings = settings.tuningsObject();
        assertEquals(2, tunings.length());
        assertEquals(1.2, tunings.getJSONObject("classic").getDouble("speed"), 0.0001);
        assertEquals(0.8, tunings.getJSONObject("hanabi").getDouble("density"), 0.0001);
        assertTrue(settings.hasCustomTuning("classic"));
        assertTrue(settings.hasCustomTuning("hanabi"));
        assertFalse(settings.hasCustomTuning("unknown"));
        assertFalse(settings.hasCustomTuning("fume"));
        assertFalse(settings.hasCustomTuning("still"));
        assertFalse(settings.hasCustomTuning(null));

        RearSettings roundTrip = RearSettings.fromJson(settings.toJson());
        assertEquals(tunings.toString(), roundTrip.tuningsObject().toString());
        assertTrue(roundTrip.hasCustomTuning("classic"));

        assertEquals("{}", RearSettings.defaults().withTuningsJson("{not json").tuningsJson);
        assertEquals("{}", RearSettings.defaults().withTuningsJson("[1,2,3]").tuningsJson);
        assertEquals("{}", RearSettings.defaults().withTuningsJson(null).tuningsJson);
        assertFalse(RearSettings.defaults().hasCustomTuning("classic"));
    }

    @Test
    public void cycleStylesFilterDuplicatesAndRotate() throws Exception {
        RearSettings defaults = RearSettings.defaults();
        assertEquals(RearSettings.STYLES, defaults.effectiveCycleStyles());
        assertEquals("fume", defaults.nextStyle());
        assertEquals("classic", defaults.withStyle("tilt").nextStyle());

        RearSettings pool = defaults.withStyle("fume").withCycleStyles(Arrays.asList(
                "hanabi", "bogus", "monet", "hanabi", null, "still"));
        assertEquals(Arrays.asList("hanabi", "monet", "still"), pool.cycleStyles);
        assertEquals(pool.cycleStyles, pool.effectiveCycleStyles());
        assertEquals("hanabi", pool.nextStyle()); // fume is not in the pool -> first entry
        assertEquals("monet", pool.withStyle("hanabi").nextStyle());
        assertEquals("still", pool.withStyle("monet").nextStyle());
        assertEquals("hanabi", pool.withStyle("still").nextStyle());

        RearSettings restored = RearSettings.fromJson(pool.toJson());
        assertEquals(pool.cycleStyles, restored.cycleStyles);
        assertEquals("hanabi", restored.nextStyle());

        JSONArray invalid = new JSONArray().put("nope").put("url");
        RearSettings allInvalid = RearSettings.fromJson(
                new JSONObject().put("cycleStyles", invalid));
        assertTrue(allInvalid.cycleStyles.isEmpty());
        assertEquals(RearSettings.STYLES, allInvalid.effectiveCycleStyles());
    }

    @Test
    public void hookStatusJsonRoundTripAndPartialMerge() throws Exception {
        HookStatus initial = new HookStatus(true, true, true, "A2.a",
                true, false, "first error", 1234L);
        HookStatus restored = HookStatus.fromJson(initial.toJson());
        assertTrue(restored.hookLoaded);
        assertTrue(restored.whitelistHooked);
        assertTrue(restored.mappingHooked);
        assertEquals("A2.a", restored.mappingClassName);
        assertTrue(restored.mamlHooked);
        assertFalse(restored.overlayMounted);
        assertEquals("first error", restored.lastError);
        assertEquals(1234L, restored.updatedAtMs);

        HookStatus merged = restored.merge(new JSONObject()
                .put("overlayMounted", true)
                .put("mappingClassName", "a.b.C")
                .put("updatedAtMs", 99999L), 5678L);
        assertTrue(merged.hookLoaded);
        assertTrue(merged.mappingHooked);
        assertTrue(merged.mamlHooked);
        assertTrue(merged.overlayMounted);
        assertEquals("a.b.C", merged.mappingClassName);
        assertEquals("first error", merged.lastError);
        assertEquals(5678L, merged.updatedAtMs); // always refreshed, never taken from the patch

        HookStatus nulls = HookStatus.fromJson(null);
        assertFalse(nulls.hookLoaded);
        assertEquals("", nulls.mappingClassName);
        assertEquals("", nulls.lastError);
        assertEquals(0L, nulls.updatedAtMs);
        assertEquals("", HookStatus.empty().merge(null, -5L).lastError);
        assertEquals(0L, HookStatus.empty().merge(null, -5L).updatedAtMs);
    }
}
