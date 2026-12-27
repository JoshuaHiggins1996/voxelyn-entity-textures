package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import org.jspecify.annotations.NonNull;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Calendar;
import java.util.Properties;


public class MonthDayProperty extends SimpleIntegerArrayProperty {


    protected MonthDayProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericIntegerSplitWithRanges(properties, propertyNum, "monthDay", "dayMonth"));
    }


    public static MonthDayProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new MonthDayProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"monthDay", "dayMonth"};
    }

    @Override
    protected int getValueFromEntity(ETFEntityRenderState entity) {
        return Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        //first 1
    }
}
