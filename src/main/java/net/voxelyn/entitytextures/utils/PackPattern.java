package net.voxelyn.entitytextures.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.voxelyn.entitytextures.ETFException;

/**
 * A regular expression from a resource pack, with a limit on the work one match may take. Java tries every way to
 * match, so a short pattern can need longer than the game will ever run, on the render thread. Written for Voxelyn
 * Entity Textures.
 */
public final class PackPattern {
    private static final int MAX_PATTERN_LENGTH = 4096;
    /** Names are far shorter; NBT matched with {@code raw:} can be long. */
    private static final int MAX_TEXT_LENGTH = 8192;
    /** Characters one match may read, going back over the text included: about 10 ms. */
    private static final int MAX_READS = 1_000_000;
    /** The most ways (as a power of two) a pattern may branch without reading a character. */
    private static final double MAX_FREE_BRANCHING = 20;

    private static final Pattern REPEAT = Pattern.compile("\\{\\s*(\\d+)");

    private final Pattern pattern;
    private boolean gaveUp;

    private PackPattern(Pattern pattern) {
        this.pattern = pattern;
    }

    /** Throws when the pattern is broken or could take too long whatever it is matched against. */
    public static PackPattern of(String regex) {
        if (regex.length() > MAX_PATTERN_LENGTH || freeBranching(regex) > MAX_FREE_BRANCHING) {
            throw new ETFException("Pattern is too long or too complex: " + shorten(regex));
        }
        return new PackPattern(Pattern.compile(regex));
    }

    /**
     * Whether the whole text matches (doesn't match, when inverted). A pattern that takes too much work is given up
     * until the pack is loaded again: neither it nor its inverse matches anything.
     */
    public boolean test(String text, boolean invert) {
        if (gaveUp || text.length() > MAX_TEXT_LENGTH) {
            return false;
        }
        try {
            return invert != pattern.matcher(new CountedText(text)).matches();
        } catch (TooMuchWork | StackOverflowError e) {
            gaveUp = true;
            ETFUtils2.logWarn("Ignoring a pattern that takes too long to match: " + shorten(pattern.pattern()), false);
            return false;
        }
    }

    /**
     * The reads counted while matching don't see a group that matches nothing: {@code (|){40}} branches 2^40 ways
     * without looking at the text. This is an upper limit for that, from counts alone, so nothing in the pattern
     * (quoting, comments) can hide a group from it: branches spread over the groups as evenly as they can be, one
     * more way for each part that can repeat or be left out, all of it as often as the groups' repeat counts say.
     */
    private static double freeBranching(String regex) {
        int groups = 0;
        int branches = 0;
        int quantifiers = 0;
        int optional = 0;
        for (int i = 0; i < regex.length(); i++) {
            switch (regex.charAt(i)) {
                case '(' -> groups++;
                case '|' -> branches++;
                case '*', '+', '?', '{' -> quantifiers++;
                default -> { }
            }
            // "\z?" branches like a group does. Not counted: "(?" and the lazy "*?", "+?" and "}?".
            if (regex.charAt(i) == '?' && (i == 0 || "(*+}".indexOf(regex.charAt(i - 1)) < 0)) {
                optional++;
            }
        }
        double groupRepeats = 1;
        double repeats = 1;
        Matcher counts = REPEAT.matcher(regex);
        while (counts.find()) {
            double count = Double.parseDouble(counts.group(1));
            if (count == 0) {
                optional++;
                continue;
            }
            repeats *= count;
            // Right after a letter, digit or class it repeats that alone; anything else could end a group.
            char before = counts.start() == 0 ? ' ' : regex.charAt(counts.start() - 1);
            if (before <= ' ' || before > '~' || before == ')' || before == '}') {
                groupRepeats *= count;
            }
        }
        double ways = (groups + 1) * log2((double) branches / (groups + 1) + 1) + Math.min(groups, quantifiers) + optional;
        return ways * groupRepeats + log2(repeats);
    }

    private static double log2(double value) {
        return Math.log(value) / Math.log(2);
    }

    private static String shorten(String regex) {
        return regex.length() > 100 ? regex.substring(0, 100) + "..." : regex;
    }

    private static final class CountedText implements CharSequence {
        private final String text;
        private int reads;

        CountedText(String text) {
            this.text = text;
        }

        @Override
        public char charAt(int index) {
            if (++reads > MAX_READS) {
                throw new TooMuchWork();
            }
            return text.charAt(index);
        }

        @Override
        public int length() {
            return text.length();
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return text.subSequence(start, end);
        }

        @Override
        public String toString() {
            return text;
        }
    }

    private static final class TooMuchWork extends RuntimeException {
        TooMuchWork() {
            super(null, null, false, false);
        }
    }
}
