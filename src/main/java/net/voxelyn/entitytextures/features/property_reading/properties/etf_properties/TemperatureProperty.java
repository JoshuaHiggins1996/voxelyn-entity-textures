package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.FloatRangeFromStringArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class TemperatureProperty extends FloatRangeFromStringArrayProperty {


    protected TemperatureProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "temperature"));
    }

    public static TemperatureProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new TemperatureProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Nullable
    @Override
    protected Float getRangeValueFromEntity(ETFEntityRenderState entity) {
        if (entity == null) return null;

        var level = entity.world();
        if (level == null) return null;

        var biome = level.getBiome(entity.blockPos());
        // Voxelyn Entity Textures: the biome's base temperature. Upstream adjusts it for height through a private game method.
        return biome.value().getBaseTemperature();
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"temperature"};
    }

}
