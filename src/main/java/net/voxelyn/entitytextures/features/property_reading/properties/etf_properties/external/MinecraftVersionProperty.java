package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;


import net.minecraft.client.Minecraft;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SemVerRangeFromStringArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;


public class MinecraftVersionProperty extends SemVerRangeFromStringArrayProperty {

    private final SemVerNumber version;

    protected MinecraftVersionProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "minecraftVersion"));
        version = new SemVerNumber(Minecraft.getInstance().getLaunchedVersion());
    }

    public static MinecraftVersionProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new MinecraftVersionProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Nullable
    @Override
    protected SemVerNumber getRangeValueFromEntity(ETFEntityRenderState entity) {
        return version;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"minecraftVersion"};
    }

}
