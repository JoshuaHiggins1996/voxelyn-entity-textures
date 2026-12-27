package net.voxelyn.entitytextures.features.property_reading.properties.etf_properties;


import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.voxelyn.entitytextures.features.property_reading.properties.generic_properties.BooleanProperty;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;

import java.util.Properties;

public class AngryProperty extends BooleanProperty {


    protected AngryProperty(Properties properties, int propertyNum) throws RandomPropertyException {
        super(getGenericBooleanThatCanNull(properties, propertyNum, "angry", "isAngry", "is_angry", "aggressive", "is_aggressive"));
    }

    public static AngryProperty getPropertyOrNull(Properties properties, int propertyNum) {
        try {
            return new AngryProperty(properties, propertyNum);
        } catch (RandomPropertyException e) {
            return null;
        }
    }


    @Override
    @Nullable
    protected Boolean getValueFromEntity(ETFEntityRenderState state) {
        if (state != null) {
            var etfEntity = state.entity();
            if (etfEntity instanceof
                    net.minecraft.world.entity.monster.Enderman
                            enderman) return enderman.isCreepy();
            if (etfEntity instanceof Blaze blaze) return blaze.isOnFire();
            if (etfEntity instanceof Guardian guardian) return guardian.getActiveAttackTarget() != null;
            if (etfEntity instanceof Vindicator vindicator) return vindicator.isAggressive();
            if (etfEntity instanceof SpellcasterIllager caster) return caster.isCastingSpell();
            if (etfEntity instanceof NeutralMob angry) return angry.isAngry();
        }
        return null;
    }


    @Override
    public @NonNull String[] getPropertyIds() {
        return new String[]{"angry", "isAngry", "is_angry", "aggressive", "is_aggressive"};
    }

}
