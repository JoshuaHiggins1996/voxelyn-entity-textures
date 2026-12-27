package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.world.entity.animal.golem.IronGolem;

public class PlayerCreatedProperty extends BooleanProperty {


    protected PlayerCreatedProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "playerCreated", "player_created"));
    }

    public static PlayerCreatedProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new PlayerCreatedProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState etfEntity) {
        if (etfEntity != null && etfEntity.entity() instanceof IronGolem golem)
            return golem.isPlayerCreated();
        return null;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"playerCreated", "player_created"};
    }

}
