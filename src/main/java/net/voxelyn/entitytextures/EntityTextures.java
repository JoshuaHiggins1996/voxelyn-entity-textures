package net.voxelyn.entitytextures;

import net.voxelyn.api.ModContext;
import net.voxelyn.api.ModInitializer;
import net.voxelyn.api.config.ConfigType;
import net.voxelyn.entitytextures.config.ETFConfig;

/** Common entry point: registers the settings (shown in the Mods menu). Everything else is client side. */
public final class EntityTextures implements ModInitializer {
    @Override
    public void onInitialize(ModContext ctx) {
        ctx.registerConfig(ConfigType.CLIENT, ETFConfig.SPEC);
        ETF.mods(ctx.mods());
    }
}
