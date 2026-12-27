package net.voxelyn.entitytextures;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.voxelyn.api.Mods;
import net.voxelyn.api.ModInfo;
import net.voxelyn.entitytextures.config.ETFConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Small static facade the carried-over Entity Texture Features code calls: settings, the mod list and a biome
 * helper. Written for Voxelyn Entity Textures; upstream's {@code ETF} class did the same job for Fabric and Forge.
 */
public final class ETF {
    public static final String MOD_ID = "entity_textures";
    public static final Logger LOGGER = LoggerFactory.getLogger("Voxelyn Entity Textures");

    private static final Holder CONFIG = new Holder();
    private static Mods mods;

    private ETF() {}

    /** Mirrors upstream's {@code ETF.config().getConfig()} call chain. */
    public static final class Holder {
        public ETFConfig getConfig() {
            return ETFConfig.INSTANCE;
        }
    }

    public static Holder config() {
        return CONFIG;
    }

    static void mods(Mods installed) {
        mods = installed;
    }

    public static List<String> modsLoaded() {
        List<String> ids = new ArrayList<>();
        if (mods != null) {
            for (ModInfo mod : mods.all()) {
                ids.add(mod.id());
            }
        }
        return ids;
    }

    public static boolean isThisModLoaded(String modId) {
        return mods != null && mods.isLoaded(modId);
    }

    public static String getBiomeString(Level world, BlockPos pos) {
        if (world == null || pos == null) return null;
        return world.getBiome(pos).unwrapKey().map(key -> key.identifier().toString()).orElse(null);
    }
}
