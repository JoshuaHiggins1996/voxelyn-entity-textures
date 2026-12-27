package net.voxelyn.entitytextures.features.property_reading.properties.optifine_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.LongRangeFromStringArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;


public class TimeOfDayProperty extends LongRangeFromStringArrayProperty {


    protected TimeOfDayProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "dayTime"));
    }

    public static TimeOfDayProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new TimeOfDayProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Nullable
    @Override
    protected Long getRangeValueFromEntity(ETFEntityRenderState entity) {
        if (entity.world() != null)
            return entity.world().getOverworldClockTime() % 24000;
        return null;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"dayTime"};
    }

}
