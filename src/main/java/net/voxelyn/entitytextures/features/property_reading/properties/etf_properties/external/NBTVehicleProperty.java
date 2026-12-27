package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.voxelyn.entitytextures.features.property_reading.properties.optifine_properties.NBTProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class NBTVehicleProperty extends NBTProperty {
    protected NBTVehicleProperty(final Properties properties, final int propertyNum, final String nbtPrefix) throws RandomPropertyException {
        super(properties, propertyNum, nbtPrefix);
    }

    public static NBTProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new NBTVehicleProperty(properties, propertyNum, "nbtVehicle");
        } catch (RandomPropertyException e) {
            return null;
        }
    }

    @Override
    protected CompoundTag getEntityNBT(final ETFEntityRenderState entity) {
        if (entity != null && entity.entity() instanceof Entity e) {
            Entity vehicle = e.getVehicle();
            return vehicle != null ? net.minecraft.advancements.predicates.NbtPredicate.getEntityTagToCompare(vehicle) : INTENTIONAL_FAILURE;
        }
        return INTENTIONAL_FAILURE;
    }
}
