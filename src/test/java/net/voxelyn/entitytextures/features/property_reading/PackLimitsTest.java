package net.voxelyn.entitytextures.features.property_reading;

import static net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.StringArrayOrRegexProperty.getStringMatcher_Regex_Pattern_List_Single;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.voxelyn.entitytextures.ETFException;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.ThrowingSupplier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** A small file in a resource pack, which a server can send, must not be able to use up the game's memory or time. */
class PackLimitsTest {
    // --- number ranges ---

    @ParameterizedTest
    @ValueSource(strings = {"1-2000000", "1-9000 10000-19000"})
    void hugeTextureListsAreRefused(String textures) {
        assertThrows(ETFException.class, () -> rules("textures.1", textures));
    }

    @Test
    void hugeWeightListsAreRefused() {
        assertThrows(ETFException.class, () -> rules("textures.1", "2", "weights.1", "1-2000000"));
    }

    @Test
    void manyRulesCantAddUpToAHugeList() {
        String[] lines = new String[200];
        for (int i = 0; i < 100; i++) {
            lines[i * 2] = "textures." + (i + 1);
            lines[i * 2 + 1] = "1-9000";
        }
        assertThrows(ETFException.class, () -> rules(lines));
    }

    @Test
    void ordinaryTextureListsStillWork() {
        var rules = rules("textures.1", "2-5 9", "weights.1", "10 1-4", "skins.2", "3");
        assertEquals(2, rules.size());
        assertEquals(Set.of(2, 3, 4, 5, 9), rules.get(0).getSuffixSet());
        assertEquals(Set.of(3), rules.get(1).getSuffixSet());
    }

    @Test
    void aConditionTakesAnyRangeWithoutListingIt() throws Exception {
        Size size = new Size("-3-2 7 100-2147483647");
        assertTrue(size.test(-3) && size.test(0) && size.test(2) && size.test(7) && size.test(Integer.MAX_VALUE));
        assertFalse(size.test(-4) || size.test(3) || size.test(8) || size.test(99));
    }

    // --- patterns ---

    @ParameterizedTest
    @ValueSource(strings = {"regex:(x+x+){1,50}y", "iregex:(X+X+){1,50}y", "!regex:(x+x+){1,50}y", "pattern:*x*x*x*x*x*x*x*x*x*x*y"})
    void aSlowPatternIsGivenUpAndDoesNotMatch(String line) {
        var matcher = getStringMatcher_Regex_Pattern_List_Single(line);
        assertFalse(within(() -> matcher.testString("x".repeat(60))));
        // It isn't tried again for the next mob either, or each one would cost the same time.
        assertFalse(within(() -> {
            boolean any = false;
            for (int i = 0; i < 100_000; i++) {
                any |= matcher.testString("x".repeat(60));
            }
            return any;
        }));
    }

    @ParameterizedTest
    @ValueSource(strings = {"regex:x(a*|b*){40}y", "regex:x(|){40}y", "regex:x(?:(?:|){7}){7}y", "regex:x\\z{2000000000}y",
            "regex:(?x)x(|) {40}y",
            "regex:(?x)x(|)#]\n{40}y", "pattern:x\\E(|){40}y", "regex:x(?:\\z?){40}y",
            "regex:x\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?\\z?y"})
    void aPatternThatBranchesWithoutReadingIsRefused(String line) {
        assertThrows(ETFException.class, () -> within(() -> getStringMatcher_Regex_Pattern_List_Single(line).testString("x")));
    }

    @Test
    void anOverlongNameOrPatternIsNotTried() {
        assertFalse(getStringMatcher_Regex_Pattern_List_Single("regex:x*").testString("x".repeat(100_000)));
        assertFalse(getStringMatcher_Regex_Pattern_List_Single("regex:(x|y)*").testString("x".repeat(100_000)));
        assertThrows(ETFException.class, () -> getStringMatcher_Regex_Pattern_List_Single("regex:" + "(".repeat(100_000)));
    }

    @Test
    void ordinaryPatternsStillWork() {
        assertTrue(matches("regex:^(Grumm|Dinnerbone|Toast)\\b.*$", "Toast the 2nd"));
        assertFalse(matches("regex:Toast", "toast"));
        assertTrue(matches("iregex:Toast", "toast"));
        assertTrue(matches("!regex:Toast", "toast"));
        assertTrue(matches("pattern:*o?st", "Toast"));
        assertTrue(matches("ipattern:TO*", "toast"));
        assertTrue(matches("pattern:a (b|c) [2]*", "a (b|c) [2] d"));
        assertTrue(matches("regex:[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}", "0123abcd-0123-0123-0123-0123456789ab"));
        assertTrue(matches("regex:(?i)(mr\\.?|mrs\\.?)? ?colou?r.*?", "Mrs. Color"));
        StringBuilder names = new StringBuilder("regex:(name0");
        for (int i = 1; i < 60; i++) {
            names.append("|name").append(i);
        }
        assertTrue(matches(names + ")", "name59"));
        assertTrue(matches("regex:.*word.*", "text ".repeat(150) + "word"));
    }

    private static boolean matches(String line, String text) {
        return getStringMatcher_Regex_Pattern_List_Single(line).testString(text);
    }

    private static boolean within(ThrowingSupplier<Boolean> work) {
        return assertTimeoutPreemptively(Duration.ofSeconds(3), work);
    }

    private static List<RandomPropertyRule> rules(String... lines) {
        return PropertiesRandomProvider.getAllValidPropertyObjects(properties(lines),
                Identifier.parse("minecraft:optifine/random/entity/pig/pig.properties"), "textures", "skins");
    }

    private static Properties properties(String... lines) {
        Properties properties = new Properties();
        for (int i = 0; i < lines.length; i += 2) {
            properties.setProperty(lines[i], lines[i + 1]);
        }
        return properties;
    }

    /** A condition on a number, as sizes, heights, moonPhase and others are. */
    private static final class Size extends SimpleIntegerArrayProperty {
        private int value;

        Size(String sizes) throws RandomPropertyException {
            super(getGenericIntegerSplitWithRanges(properties("sizes.1", sizes), 1, "sizes"));
        }

        boolean test(int value) {
            this.value = value;
            return testEntityInternal(null);
        }

        @Override
        protected int getValueFromEntity(ETFEntityRenderState entity) {
            return value;
        }

        @Override
        public String[] getPropertyIds() {
            return new String[]{"sizes"};
        }
    }
}
