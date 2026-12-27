package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;


public class HardcoreProperty extends BooleanProperty {

    protected HardcoreProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "hardcore"));
    }

    public static HardcoreProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new HardcoreProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState entity) {
        if (entity != null) {
            return entity.world().getLevelData().isHardcore();
        }
        return null;
    }

    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"hardcore"};
    }

}
