package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.SimpleIntegerArrayProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;


public class TextureRuleIndexProperty extends SimpleIntegerArrayProperty {


    protected TextureRuleIndexProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericIntegerSplitWithRanges(properties, propertyNum, "textureRule", "texture_rule"));
    }


    public static TextureRuleIndexProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new TextureRuleIndexProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"textureRule", "texture_rule"};
    }

    @Override
    protected int getValueFromEntity(ETFEntityRenderState entity) {
        int val = ETFManager.getInstance().LAST_RULE_INDEX_OF_ENTITY.get(entity.uuid());
        return Math.max(val, 0);
    }
}
