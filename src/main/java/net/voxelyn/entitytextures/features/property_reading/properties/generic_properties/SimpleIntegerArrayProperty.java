package net.voxelyn.entitytextures.features.property_reading.properties.generic_properties;


import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.ETFException;
import net.voxelyn.entitytextures.features.property_reading.PropertiesRandomProvider;
import net.voxelyn.entitytextures.features.property_reading.properties.RandomProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;
import net.voxelyn.entitytextures.utils.ETFUtils2;

import java.util.*;
import java.util.regex.Pattern;


/**
 * A simpler implementation of {@link NumberRangeFromStringArrayProperty} holding the already parsed integer ranges
 * of the property, instead of parsing the ranges each time
 * <p>
 * also holding some static methods used by {@link PropertiesRandomProvider}
 */
public abstract class SimpleIntegerArrayProperty extends RandomProperty {


    /** The most numbers {@link #getGenericIntegerList} writes out from one property. */
    public static final int MAX_LISTED = 10_000;

    private final IntRange[] ARRAY;

    protected SimpleIntegerArrayProperty(IntRange[] array) throws RandomPropertyException {
        if (array == null || array.length == 0)
            throw new RandomPropertyException(getPropertyId() + " property was broken");
        ARRAY = array;
    }

    /**
     * Every number of the property written out, for lists of textures and weights. Throws when there are too many:
     * a range of a few characters can stand for billions.
     */
    @Nullable
    public static Integer[] getGenericIntegerList(Properties props, int num, String... propertyNames) {
        IntRange[] ranges = getGenericIntegerSplitWithRanges(props, num, propertyNames);
        if (ranges == null) return null;

        long size = 0;
        for (IntRange range : ranges) {
            size += (long) range.getHigher() - range.getLower() + 1;
        }
        if (size > MAX_LISTED) {
            throw new ETFException("Too many numbers (" + size + ") in " + propertyNames[0] + "." + num);
        }

        List<Integer> integers = new ArrayList<>();
        for (IntRange range : ranges) {
            for (long i = range.getLower(); i <= range.getHigher(); i++) {
                integers.add((int) i);
            }
        }
        return integers.toArray(new Integer[0]);
    }

    @Nullable
    public static IntRange[] getGenericIntegerSplitWithRanges(Properties props, int num, String... propertyNames) {
        if (propertyNames.length == 0)
            throw new IllegalArgumentException("propertyNames is empty in IntegerArrayProperty");
        for (String propertyName :
                propertyNames) {
            if (propertyName != null && !propertyName.isBlank() && props.containsKey(propertyName + "." + num)) {
                String dataFromProps = props.getProperty(propertyName + "." + num).strip().replaceAll("[)(]", "");
                ArrayList<IntRange> integers = new ArrayList<>();
                for (String data : dataFromProps.split("\\s+")) {
                    // check if range
                    data = data.strip();
                    if (!data.replaceAll("\\D", "").isEmpty()) {
                        try {
                            if (data.contains("-")) {
                                integers.add(getIntRange(data));
                            } else {
                                int single = Integer.parseInt(data.replaceAll("\\D", ""));
                                integers.add(new IntRange(single, single));
                            }
                        } catch (NumberFormatException e) {
                            ETFUtils2.logWarn("properties files number error in " + propertyName + " category");
                            return null;
                        }
                    }
                }
                return integers.toArray(new IntRange[0]);
            }
        }
        return null;
    }

    private static final Pattern RANGE_PATTERN = Pattern.compile("(\\d+|-\\d+)-(\\d+|-\\d+)");

    public static IntRange getIntRange(String rawRange) {
        // assume rawRange =  "20-56"  but can be "-64-56", "-30--10"  or "-14"
        String numberOnlyString = rawRange.trim().replaceAll("[^0-9-]", "");
        try {
            if (RANGE_PATTERN.matcher(numberOnlyString).matches()) {
                String[] str = numberOnlyString.split("(?<!^|-)-");
                int small = Integer.parseInt(str[0]);
                int large = Integer.parseInt(str[1]);
                return new IntRange(small, large);
            } else {
                int single = Integer.parseInt(numberOnlyString);
                return new IntRange(single, single);
            }
        } catch (Exception e) {
            ETFUtils2.logError("Error parsing range: " + rawRange);
            throw new ETFException("Error parsing range: " + rawRange, e);
        }
    }


    @Override
    public boolean testEntityInternal(ETFEntityRenderState entity) {
        int entityInteger = getValueFromEntity(entity);
        for (IntRange range : ARRAY) {
            if (range.isWithinRange(entityInteger)) return true;
        }
        return false;
    }

    protected abstract int getValueFromEntity(ETFEntityRenderState entity);

    @Override
    protected String getPrintableRuleInfo() {
        return Arrays.toString(ARRAY);
    }

    public static class IntRange {
        private final int lower;
        private final int higher;

        public IntRange(int left, int right) {
            if (left > right) {
                higher = left;
                lower = right;
            } else {
                higher = right;
                lower = left;
            }
        }

        public boolean isWithinRange(int value) {
            return value >= getLower() && value <= getHigher();
        }

        @Override
        public String toString() {
            return lower == higher ? String.valueOf(lower) : lower + "-" + higher;
        }

        public int getLower() {
            return lower;
        }

        public int getHigher() {
            return higher;
        }
    }
}
