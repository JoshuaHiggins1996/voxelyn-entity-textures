package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties.external;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.ETF;
import net.voxelyn.entitytextures.features.property_reading.properties.RandomProperty;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.StringArrayOrRegexProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class ModLoadedProperty extends StringArrayOrRegexProperty {


    private final boolean matched;

    protected ModLoadedProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(RandomProperty.readPropertiesOrThrow(properties, propertyNum, "modLoaded", "modsLoaded"));

        boolean matches = false;
        assert ETF.modsLoaded() != null;
        for (String modId : ETF.modsLoaded()) {
            if (MATCHER.testString(modId)) {
                matches = true;
                break;
            }
        }
        matched = matches;
    }

    public static ModLoadedProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new ModLoadedProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    public @Nullable String getValueFromEntity(ETFEntityRenderState etfEntity) {
        return null;
    }

    @Override
    public boolean testEntity(final ETFEntityRenderState entity, final boolean isUpdate) {
        return matched;
    }

    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"modLoaded", "modsLoaded"};
    }

    @Override
    protected boolean shouldForceLowerCaseCheck() {
        return false;
    }


}
