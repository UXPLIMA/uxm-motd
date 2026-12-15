package com.uxplima.motd.domain.font;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GlyphAdvances {

    public static final int DEFAULT_ADVANCE = 6;

    public static final int BOLD_EXTRA = 1;

    private static final Pattern ROW = Pattern.compile("([0-9A-Fa-f]{1,6})\\s+([0-9A-Fa-f]{1,6})\\s+([0-9]{1,3})");

    private static final String RESOURCE = "/com/uxplima/motd/font/default-advances.txt";

    private static final GlyphAdvances DEFAULT_FONT = load();

    private final int[] firstCodepoint;
    private final int[] lastCodepoint;
    private final int[] advance;

    private GlyphAdvances(int[] firstCodepoint, int[] lastCodepoint, int[] advance) {
        this.firstCodepoint = firstCodepoint;
        this.lastCodepoint = lastCodepoint;
        this.advance = advance;
    }

    public static GlyphAdvances defaultFont() {
        return DEFAULT_FONT;
    }

    public static GlyphAdvances parse(List<String> lines) {
        Objects.requireNonNull(lines, "lines");
        List<int[]> rows = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.charAt(0) == '#') {
                continue;
            }
            Matcher fields = ROW.matcher(line);
            if (!fields.matches()) {
                throw new IllegalArgumentException("a font advance line needs three fields, got: " + line);
            }
            rows.add(new int[] {
                Integer.parseInt(fields.group(1), 16),
                Integer.parseInt(fields.group(2), 16),
                Integer.parseInt(fields.group(3))
            });
        }
        rows.sort((left, right) -> Integer.compare(left[0], right[0]));

        int[] first = new int[rows.size()];
        int[] last = new int[rows.size()];
        int[] width = new int[rows.size()];
        for (int index = 0; index < rows.size(); index++) {
            int[] row = rows.get(index);
            if (row[1] < row[0]) {
                throw new IllegalArgumentException("a font advance range ends before it starts: " + row[0]);
            }
            if (index > 0 && row[0] <= last[index - 1]) {
                throw new IllegalArgumentException("two font advance ranges overlap at codepoint " + row[0]);
            }
            first[index] = row[0];
            last[index] = row[1];
            width[index] = row[2];
        }
        return new GlyphAdvances(first, last, width);
    }

    public int advanceOf(int codepoint, boolean bold) {
        int base = baseAdvanceOf(codepoint);
        return bold && base > 0 ? base + BOLD_EXTRA : base;
    }

    private int baseAdvanceOf(int codepoint) {
        int index = Arrays.binarySearch(firstCodepoint, codepoint);
        if (index >= 0) {
            return advance[index];
        }
        int candidate = -index - 2;
        if (candidate >= 0 && codepoint <= lastCodepoint[candidate]) {
            return advance[candidate];
        }
        return DEFAULT_ADVANCE;
    }

    private static GlyphAdvances load() {
        try (InputStream stream = GlyphAdvances.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) {
                throw new IllegalStateException("the font advance table is missing from the jar: " + RESOURCE);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                return parse(reader.lines().toList());
            }
        } catch (IOException unreadable) {
            throw new UncheckedIOException("cannot read the font advance table " + RESOURCE, unreadable);
        }
    }
}
