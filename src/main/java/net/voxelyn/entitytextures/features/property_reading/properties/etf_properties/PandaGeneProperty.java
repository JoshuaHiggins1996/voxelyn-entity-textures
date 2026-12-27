package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.StringArrayOrRegexProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

import net.minecraft.world.entity.animal.panda.Panda;

public class PandaGeneProperty extends StringArrayOrRegexProperty {


    protected PandaGeneProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(readPropertiesOrThrow(properties, propertyNum, "hiddenGene", "gene"));
    }

    public static PandaGeneProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new PandaGeneProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    protected boolean shouldForceLowerCaseCheck() {
        return true;
    }

    @Override
    @Nullable
    protected String getValueFromEntity(ETFEntityRenderState entityETF) {
        if (entityETF != null) {
            if (entityETF.entity() instanceof Panda panda) {
                return panda.getHiddenGene().getSerializedName();
            }
        }
        return null;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"hiddenGene", "gene"};
    }

}
