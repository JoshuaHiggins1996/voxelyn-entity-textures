package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class ClientPlayerProperty extends BooleanProperty {


    protected ClientPlayerProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "isClientPlayer", "clientPlayer"));
    }

    public static ClientPlayerProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new ClientPlayerProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState etfEntity) {
        return etfEntity != null && etfEntity.entity() instanceof Player entity
                && Minecraft.getInstance().player != null
                && entity.getUUID().equals(Minecraft.getInstance().player.getUUID());
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"isClientPlayer", "clientPlayer"};
    }

}
