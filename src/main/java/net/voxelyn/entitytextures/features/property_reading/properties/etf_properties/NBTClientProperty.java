package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.voxelyn.entitytextures.features.property_reading.properties.optifine_properties.NBTProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class NBTClientProperty extends NBTProperty {
    protected NBTClientProperty(final Properties properties, final int propertyNum, final String nbtPrefix) throws RandomPropertyException {
        super(properties, propertyNum, nbtPrefix);
    }

    public static NBTProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new NBTClientProperty(properties, propertyNum, "nbtClient");
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Override
    protected CompoundTag getEntityNBT(final ETFEntityRenderState entity) {
        if (Minecraft.getInstance().player != null) {
            return net.minecraft.advancements.predicates.NbtPredicate.getEntityTagToCompare(Minecraft.getInstance().player);
        }
        return INTENTIONAL_FAILURE;
    }
}
