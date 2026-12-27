package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.FloatRangeFromStringArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.client.Minecraft;

public class DistanceToPlayerProperty extends FloatRangeFromStringArrayProperty {


    protected DistanceToPlayerProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "distance", "distanceFromPlayer"));
    }

    public static DistanceToPlayerProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new DistanceToPlayerProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Nullable
    @Override
    protected Float getRangeValueFromEntity(ETFEntityRenderState entity) {
        if (Minecraft.getInstance().player == null)
            return null;
        return entity.distanceTo(Minecraft.getInstance().player);
    }

    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"distance", "distanceFromPlayer"};
    }

}
