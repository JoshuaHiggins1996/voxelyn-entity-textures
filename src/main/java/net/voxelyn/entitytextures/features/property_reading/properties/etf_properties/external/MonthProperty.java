package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import org.jspecify.annotations.NonNull;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Calendar;
import java.util.Properties;


public class MonthProperty extends SimpleIntegerArrayProperty {


    protected MonthProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericIntegerSplitWithRanges(properties, propertyNum, "month"));
    }


    public static MonthProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new MonthProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"month"};
    }

    @Override
    protected int getValueFromEntity(ETFEntityRenderState entity) {
        return Calendar.getInstance().get(Calendar.MONTH);
        //january 0
    }
}
