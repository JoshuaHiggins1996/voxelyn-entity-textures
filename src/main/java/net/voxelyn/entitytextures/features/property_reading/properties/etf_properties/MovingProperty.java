package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class MovingProperty extends BooleanProperty {


    protected MovingProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "moving", "is_moving"));
    }

    public static MovingProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new MovingProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState etfEntity) {
        return etfEntity.velocity().horizontalDistance() != 0;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"moving", "is_moving"};
    }

}
