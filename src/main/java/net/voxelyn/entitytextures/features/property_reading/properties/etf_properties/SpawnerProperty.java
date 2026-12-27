package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.ETFApi;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class SpawnerProperty extends BooleanProperty {


    protected SpawnerProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "isSpawner", "spawner"));
    }

    public static SpawnerProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new SpawnerProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState etfEntity) {
        if (etfEntity != null) {
            return etfEntity.uuid().getLeastSignificantBits() == ETFApi.ETF_SPAWNER_MARKER;
        }
        return null;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"isSpawner", "spawner"};
    }

}
