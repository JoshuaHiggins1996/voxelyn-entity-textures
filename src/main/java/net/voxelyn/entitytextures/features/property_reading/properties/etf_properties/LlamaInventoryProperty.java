package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.world.entity.animal.equine.Llama;

public class LlamaInventoryProperty extends SimpleIntegerArrayProperty {


    protected LlamaInventoryProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericIntegerSplitWithRanges(properties, propertyNum, "llamaInventory"));
    }

    public static LlamaInventoryProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new LlamaInventoryProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"llamaInventory"};
    }

    @Override
    protected int getValueFromEntity(ETFEntityRenderState entity) {
        if (entity != null && entity.entity() instanceof Llama llama)
            return llama.getInventoryColumns();
        return Integer.MIN_VALUE;
    }
}
