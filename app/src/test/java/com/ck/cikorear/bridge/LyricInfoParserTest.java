package com.ck.cikorear.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

/** Protocol-shape tests for the Ciko {@code lyricInfo} -> Folia {@code track} bridge. */
public class LyricInfoParserTest {

    @Test
    public void rawLyricProducesPerWordSeconds() {
        String json = "{"
                + "\"songName\":\"夜曲\","
                + "\"artist\":\"Ciko\","
                + "\"songId\":\"42\","
                + "\"rawLyric\":\"[00:12.340]<00:12.340>你<00:12.500>好<00:13.000>\","
                + "\"lyric\":\"[00:12.340]你好\""
                + "}";

        LyricInfoParser.Result result = LyricInfoParser.parse(json, false);

        assertEquals(1, result.lines.size());
        LyricInfoParser.Line line = result.lines.get(0);
        assertEquals("你好", line.fullText);
        assertEquals(12.34, line.startTime, 0.0001);
        assertEquals(13.00, line.endTime, 0.0001);
        assertFalse(line.sentenceTimed);
        assertEquals(2, line.words.size());

        LyricInfoParser.Word first = line.words.get(0);
        assertEquals("你", first.text);
        assertEquals(12.34, first.startTime, 0.0001);
        assertEquals(12.50, first.endTime, 0.0001);

        LyricInfoParser.Word second = line.words.get(1);
        assertEquals("好", second.text);
        assertEquals(12.50, second.startTime, 0.0001);
        assertEquals(13.00, second.endTime, 0.0001);
    }

    @Test
    public void lyricFallbackProducesSentenceTimedLineWithSingleWord() {
        String json = "{"
                + "\"songName\":\"T\","
                + "\"songId\":\"7\","
                + "\"lyric\":\"[00:01.00]Hello\\n[00:03.000]World\""
                + "}";

        LyricInfoParser.Result result = LyricInfoParser.parse(json, true);

        assertEquals(2, result.lines.size());
        LyricInfoParser.Line hello = result.lines.get(0);
        assertEquals("Hello", hello.fullText);
        assertEquals(1.0, hello.startTime, 0.0001);
        assertEquals(3.0, hello.endTime, 0.0001);
        assertTrue(hello.sentenceTimed);
        assertEquals(1, hello.words.size());
        assertEquals(1.0, hello.words.get(0).startTime, 0.0001);
        assertEquals(3.0, hello.words.get(0).endTime, 0.0001);

        LyricInfoParser.Line world = result.lines.get(1);
        assertEquals(3.0, world.startTime, 0.0001);
        assertEquals(7.0, world.endTime, 0.0001);
        assertTrue(world.endTime >= world.startTime);
    }

    @Test
    public void translationAlignsWithinToleranceOnly() {
        String json = "{"
                + "\"songName\":\"T\","
                + "\"songId\":\"9\","
                + "\"lyric\":\"[00:01.00]A\\n[00:05.00]B\","
                + "\"translation\":\"[00:01.10]甲\\n[00:05.60]乙\""
                + "}";

        LyricInfoParser.Result aligned = LyricInfoParser.parse(json, true);
        assertEquals("甲", aligned.lines.get(0).translation);
        assertNull(aligned.lines.get(1).translation);

        LyricInfoParser.Result hidden = LyricInfoParser.parse(json, false);
        assertNull(hidden.lines.get(0).translation);
        assertNull(hidden.lines.get(1).translation);
    }

    @Test
    public void malformedInputIsSafe() {
        assertTrue(LyricInfoParser.parse(null, true).isEmpty());
        assertTrue(LyricInfoParser.parse("", true).isEmpty());
        assertTrue(LyricInfoParser.parse("not json", true).isEmpty());
        assertTrue(LyricInfoParser.parse("{}", true).isEmpty());
        assertTrue(LyricInfoParser.parse(
                "{\"rawLyric\":\"[bad]x\\n[]y\",\"lyric\":\"[zz]z\"}", true).isEmpty());

        LyricInfoParser.Result result = LyricInfoParser.parse("{}", true);
        JSONObject track = LyricInfoParser.toTrackJson(result, null, "Fallback", "Artist", "5");
        assertNotNull(track);
        assertEquals("ciko:5", track.optString("id"));
        assertEquals("Fallback", track.optString("title"));
        assertEquals("Artist", track.optString("artist"));
        assertEquals(0, track.optJSONArray("lines").length());
    }

    @Test
    public void trackJsonMatchesEngineContract() throws Exception {
        String json = "{"
                + "\"songName\":\"夜曲\","
                + "\"artist\":\"Ciko\","
                + "\"songId\":\"42\","
                + "\"album\":\"Album\","
                + "\"rawLyric\":\"[00:12.340]<00:12.340>你<00:12.500>好<00:13.000>\""
                + "}";

        LyricInfoParser.Result result = LyricInfoParser.parse(json, true);
        JSONObject track = LyricInfoParser.toTrackJson(
                result, "data:image/webp;base64,AAAA", null, null, null);

        assertEquals("ciko:42", track.getString("id"));
        assertEquals("夜曲", track.getString("title"));
        assertEquals("Ciko", track.getString("artist"));
        assertEquals("data:image/webp;base64,AAAA", track.getString("cover"));

        JSONArray lines = track.getJSONArray("lines");
        assertEquals(1, lines.length());
        JSONObject line = lines.getJSONObject(0);
        assertEquals(12.34, line.getDouble("startTime"), 0.0001);
        assertEquals(13.00, line.getDouble("endTime"), 0.0001);
        assertEquals("你好", line.getString("fullText"));
        assertFalse(line.optBoolean("sentenceTimed", false));

        JSONArray words = line.getJSONArray("words");
        assertEquals(2, words.length());
        for (int i = 0; i < words.length(); i++) {
            JSONObject word = words.getJSONObject(i);
            assertEquals(3, word.length());
            assertTrue(word.has("text"));
            assertTrue(word.has("startTime"));
            assertTrue(word.has("endTime"));
            assertTrue(word.getDouble("endTime") >= word.getDouble("startTime"));
        }
    }

    @Test
    public void linesStayStrictlyAscending() {
        String json = "{"
                + "\"lyric\":\"[00:05.00]B\\n[00:01.00]A\\n[00:01.00]A2\\n[00:09.00]C\""
                + "}";

        LyricInfoParser.Result result = LyricInfoParser.parse(json, false);

        assertEquals(3, result.lines.size());
        for (int i = 1; i < result.lines.size(); i++) {
            assertTrue(result.lines.get(i).startTime
                    > result.lines.get(i - 1).startTime);
        }
        assertEquals("A", result.lines.get(0).fullText);
        assertEquals("B", result.lines.get(1).fullText);
        assertEquals("C", result.lines.get(2).fullText);
    }
}
