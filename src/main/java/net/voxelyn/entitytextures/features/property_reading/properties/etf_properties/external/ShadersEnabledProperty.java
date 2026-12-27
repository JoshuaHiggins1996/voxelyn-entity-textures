package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;


public class ShadersEnabledProperty extends BooleanProperty {


    protected ShadersEnabledProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "usingShaders"));
    }

    public static ShadersEnabledProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new ShadersEnabledProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState entity) {
        // Voxelyn Entity Textures: there is no shader state to ask yet, so this is always false.
        return false;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"usingShaders"};
    }

}
