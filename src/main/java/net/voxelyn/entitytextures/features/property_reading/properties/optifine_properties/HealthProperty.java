package net.voxelyn.entitytextures.features.property_reading.properties.optifine_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.FloatRangeFromStringArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class HealthProperty extends FloatRangeFromStringArrayProperty {

    private final boolean isPercentage;

    protected HealthProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "health"));
        isPercentage = originalInput.contains("%");
    }

    public static HealthProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new HealthProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Nullable
    @Override
    protected Float getRangeValueFromEntity(ETFEntityRenderState entity) {
        if (entity != null && entity.entity() instanceof LivingEntity alive) {
            float health = alive.getHealth();
            //integer required by optifine when it is percentage
            return isPercentage ? Mth.ceil(health / alive.getMaxHealth() * 100) : health;
        }
        return null;
    }

    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"health"};
    }

}
