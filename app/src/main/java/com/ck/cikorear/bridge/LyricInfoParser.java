package com.ck.cikorear.bridge;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts Ciko's {@code lyricInfo} JSON (Enhanced LRC / plain LRC) into Folia's {@code track}
 * payload. Pure Java + org.json only, so it can be unit tested on the JVM.
 *
 * <p>All engine times are seconds (double); Ciko publishes milliseconds inside LRC timestamps.</p>
 */
public final class LyricInfoParser {

    /** Default span for a line whose end cannot be derived from the next line. */
    private static final double DEFAULT_LINE_SPAN = 4.0;
    /** Trailing span used when the last word has no explicit end marker. */
    private static final double TRAILING_WORD_SPAN = 0.4;
    /** Engine validator rejects zero-length words; keep a visible minimum. */
    private static final double MIN_WORD_SPAN = 0.04;
    /** Translation lines are matched to lyric lines within this window. */
    private static final double TRANSLATION_TOLERANCE = 0.15;

    private static final Pattern LEADING_TIMESTAMP =
            Pattern.compile("^\\[(\\d{1,2}):(\\d{1,2})(?:[.:](\\d{1,3}))?\\]");
    private static final Pattern WORD_TAG =
            Pattern.compile("<(\\d{1,2}):(\\d{1,2})(?:[.:](\\d{1,3}))?>([^<]*)");

    private LyricInfoParser() {
    }

    public static final class Word {
        public final String text;
        public final double startTime;
        public double endTime;

        Word(String text, double startTime) {
            this.text = text;
            this.startTime = startTime;
        }
    }

    public static final class Line {
        public final double startTime;
        public double endTime;
        public String fullText = "";
        public String translation;
        public boolean sentenceTimed;
        public final List<Word> words = new ArrayList<>();
        /** Timestamp of a trailing empty {@code <mm:ss.xxx>} tag, i.e. the explicit line end. */
        double endHint = Double.NaN;

        Line(double startTime) {
            this.startTime = startTime;
        }
    }

    public static final class Result {
        public String songName = "";
        public String artist = "";
        public String songId = "";
        public String album = "";
        public final List<Line> lines = new ArrayList<>();

        public boolean isEmpty() {
            return lines.isEmpty();
        }
    }

    /**
     * @param lyricInfoJson raw {@code lyricInfo} metadata extras value, may be null/garbage
     * @param withTranslation keep translations only when the user enabled them
     */
    public static Result parse(String lyricInfoJson, boolean withTranslation) {
        Result result = new Result();
        if (lyricInfoJson == null || lyricInfoJson.trim().isEmpty()) {
            return result;
        }
        JSONObject json;
        try {
            json = new JSONObject(lyricInfoJson);
        } catch (Throwable t) {
            return result;
        }
        result.songName = optString(json, "songName");
        result.artist = optString(json, "artist");
        result.songId = optString(json, "songId");
        result.album = optString(json, "album");

        List<Line> lines = parseRaw(optString(json, "rawLyric"));
        if (lines.isEmpty()) {
            lines = parseLrc(optString(json, "lyric"));
        }
        if (withTranslation) {
            applyTranslations(lines, parseTranslation(optString(json, "translation")));
        }
        result.lines.addAll(normalize(lines));
        return result;
    }

    /**
     * Builds the engine's {@code track} object. {@code result} may be null or empty: metadata from
     * the media session then fills the title/artist and the track simply has no lyric lines.
     */
    public static JSONObject toTrackJson(Result result, String cover, String fallbackTitle,
                                         String fallbackArtist, String fallbackId) {
        JSONObject track = new JSONObject();
        try {
            String songId = result != null && !result.songId.isEmpty() ? result.songId : fallbackId;
            String title = result != null && !result.songName.isEmpty()
                    ? result.songName : fallbackTitle;
            String artist = result != null && !result.artist.isEmpty()
                    ? result.artist : fallbackArtist;

            track.put("id", songId == null || songId.isEmpty() ? "ciko:unknown" : "ciko:" + songId);
            track.put("title", title == null ? "" : title);
            track.put("artist", artist == null ? JSONObject.NULL : artist);
            if (cover != null && !cover.isEmpty()) {
                track.put("cover", cover);
            }
            JSONArray array = new JSONArray();
            if (result != null) {
                for (Line line : result.lines) {
                    array.put(lineJson(line));
                }
            }
            track.put("lines", array);
        } catch (Throwable t) {
            // JSONObject only rejects non-finite doubles, which normalize() already filters out.
        }
        return track;
    }

    private static JSONObject lineJson(Line line) throws Exception {
        JSONObject json = new JSONObject();
        json.put("startTime", line.startTime);
        json.put("endTime", Math.max(line.endTime, line.startTime));
        json.put("fullText", line.fullText);
        JSONArray words = new JSONArray();
        for (Word word : line.words) {
            JSONObject w = new JSONObject();
            w.put("text", word.text);
            w.put("startTime", word.startTime);
            w.put("endTime", Math.max(word.endTime, word.startTime));
            words.put(w);
        }
        json.put("words", words);
        if (line.sentenceTimed) {
            json.put("sentenceTimed", true);
        }
        if (line.translation != null && !line.translation.isEmpty()) {
            json.put("translation", line.translation);
        }
        return json;
    }

    /** Enhanced LRC: {@code [mm:ss.xxx]<mm:ss.xxx>word<mm:ss.xxx>word...}. */
    private static List<Line> parseRaw(String raw) {
        List<Line> lines = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return lines;
        }
        for (String physical : raw.split("\n")) {
            if (physical.trim().isEmpty()) {
                continue;
            }
            Leading leading = leading(physical);
            if (leading.times.isEmpty()) {
                continue;
            }
            Line line = new Line(leading.times.get(0));
            Matcher matcher = WORD_TAG.matcher(leading.rest);
            while (matcher.find()) {
                String text = matcher.group(4);
                double start = timestamp(matcher.group(1), matcher.group(2), matcher.group(3));
                if (text == null || text.isEmpty()) {
                    line.endHint = start;
                    continue;
                }
                line.words.add(new Word(text, start));
            }
            if (line.words.isEmpty()) {
                String text = leading.rest.trim();
                if (text.isEmpty()) {
                    continue;
                }
                line.fullText = text;
                line.sentenceTimed = true;
                line.words.add(new Word(text, line.startTime));
            } else {
                line.fullText = joinText(line.words).trim();
                if (line.fullText.isEmpty()) {
                    continue;
                }
            }
            lines.add(line);
        }
        sortAndDedupe(lines);
        fillEnds(lines);
        return lines;
    }

    /** Plain LRC fallback: {@code [mm:ss.xx]text}, one synthetic word per line. */
    private static List<Line> parseLrc(String lrc) {
        List<Line> lines = new ArrayList<>();
        if (lrc == null || lrc.trim().isEmpty()) {
            return lines;
        }
        for (String physical : lrc.split("\n")) {
            if (physical.trim().isEmpty()) {
                continue;
            }
            Leading leading = leading(physical);
            if (leading.times.isEmpty()) {
                continue;
            }
            String text = leading.rest.trim();
            if (text.isEmpty()) {
                continue;
            }
            for (double time : leading.times) {
                Line line = new Line(time);
                line.fullText = text;
                line.sentenceTimed = true;
                lines.add(line);
            }
        }
        sortAndDedupe(lines);
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            double next = i + 1 < lines.size() ? lines.get(i + 1).startTime : Double.NaN;
            double end = !Double.isNaN(next) && next > line.startTime
                    ? next : line.startTime + DEFAULT_LINE_SPAN;
            line.endTime = end;
            line.words.add(new Word(line.fullText, line.startTime));
            line.words.get(0).endTime = end;
        }
        return lines;
    }

    private static List<Line> parseTranslation(String translation) {
        List<Line> lines = new ArrayList<>();
        if (translation == null || translation.trim().isEmpty()) {
            return lines;
        }
        for (String physical : translation.split("\n")) {
            if (physical.trim().isEmpty()) {
                continue;
            }
            Leading leading = leading(physical);
            if (leading.times.isEmpty()) {
                continue;
            }
            String text = leading.rest.trim();
            if (text.isEmpty()) {
                continue;
            }
            for (double time : leading.times) {
                Line line = new Line(time);
                line.fullText = text;
                lines.add(line);
            }
        }
        lines.sort(Comparator.comparingDouble(line -> line.startTime));
        return lines;
    }

    private static void applyTranslations(List<Line> lines, List<Line> translations) {
        if (lines.isEmpty() || translations.isEmpty()) {
            return;
        }
        boolean[] used = new boolean[translations.size()];
        for (Line line : lines) {
            int best = -1;
            double bestDelta = TRANSLATION_TOLERANCE + 1e-6;
            for (int i = 0; i < translations.size(); i++) {
                if (used[i]) {
                    continue;
                }
                double delta = Math.abs(translations.get(i).startTime - line.startTime);
                if (delta <= bestDelta) {
                    bestDelta = delta;
                    best = i;
                }
            }
            if (best >= 0) {
                line.translation = translations.get(best).fullText;
                used[best] = true;
            }
        }
    }

    private static void fillEnds(List<Line> lines) {
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            double nextStart = i + 1 < lines.size() ? lines.get(i + 1).startTime : Double.NaN;
            double lastWordStart = line.words.isEmpty()
                    ? line.startTime : line.words.get(line.words.size() - 1).startTime;
            double lineEnd;
            if (!Double.isNaN(nextStart) && nextStart > line.startTime) {
                lineEnd = nextStart;
            } else if (!Double.isNaN(line.endHint) && line.endHint > lastWordStart) {
                lineEnd = line.endHint;
            } else {
                lineEnd = lastWordStart + TRAILING_WORD_SPAN;
            }
            for (int j = 0; j < line.words.size(); j++) {
                Word word = line.words.get(j);
                double end = j + 1 < line.words.size()
                        ? line.words.get(j + 1).startTime : lineEnd;
                word.endTime = Math.max(end, word.startTime + MIN_WORD_SPAN);
            }
            line.endTime = Math.max(lineEnd, line.startTime);
            if (!line.words.isEmpty()) {
                line.endTime = Math.max(line.endTime, line.words.get(line.words.size() - 1).endTime);
            }
        }
    }

    /**
     * Drops malformed/duplicate rows and guarantees strictly increasing {@code startTime}: the
     * engine binary-searches lines by start time, so equal timestamps would misalign lookups.
     */
    private static List<Line> normalize(List<Line> lines) {
        List<Line> out = new ArrayList<>();
        for (Line line : lines) {
            if (line == null || line.fullText == null || line.fullText.trim().isEmpty()) {
                continue;
            }
            if (Double.isNaN(line.startTime) || Double.isInfinite(line.startTime)
                    || Double.isNaN(line.endTime) || Double.isInfinite(line.endTime)) {
                continue;
            }
            if (!out.isEmpty() && line.startTime <= out.get(out.size() - 1).startTime) {
                continue;
            }
            line.fullText = line.fullText.trim();
            line.endTime = Math.max(line.endTime, line.startTime);
            out.add(line);
        }
        return out;
    }

    private static void sortAndDedupe(List<Line> lines) {
        lines.sort(Comparator.comparingDouble(line -> line.startTime));
    }

    private static String joinText(List<Word> words) {
        StringBuilder builder = new StringBuilder();
        for (Word word : words) {
            builder.append(word.text);
        }
        return builder.toString();
    }

    private static String optString(JSONObject json, String key) {
        String value = json.optString(key, "");
        return value == null ? "" : value;
    }

    private static Leading leading(String line) {
        List<Double> times = new ArrayList<>();
        String rest = line.trim();
        while (true) {
            Matcher matcher = LEADING_TIMESTAMP.matcher(rest);
            if (!matcher.find()) {
                break;
            }
            times.add(timestamp(matcher.group(1), matcher.group(2), matcher.group(3)));
            rest = rest.substring(matcher.end());
        }
        return new Leading(times, rest);
    }

    private static double timestamp(String minutes, String seconds, String fraction) {
        int min = parseInt(minutes);
        int sec = parseInt(seconds);
        int millis = 0;
        if (fraction != null && !fraction.isEmpty()) {
            int value = parseInt(fraction);
            if (fraction.length() == 1) {
                millis = value * 100;
            } else if (fraction.length() == 2) {
                millis = value * 10;
            } else {
                millis = value;
            }
        }
        return min * 60.0 + sec + millis / 1000.0;
    }

    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static final class Leading {
        final List<Double> times;
        final String rest;

        Leading(List<Double> times, String rest) {
            this.times = Collections.unmodifiableList(times);
            this.rest = rest;
        }
    }
}
