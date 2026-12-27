package net.voxelyn.entitytextures.config;

import net.voxelyn.api.config.ConfigSpec;
import net.voxelyn.entitytextures.features.property_reading.properties.RandomProperties;

/**
 * This mod's settings. Written for Voxelyn Entity Textures; it keeps the field and method names the carried-over
 * Entity Texture Features code reads, backed by a Voxelyn {@link ConfigSpec} instead of upstream's own config
 * library and screens. Settings upstream has that are not listed in {@link #SPEC} are fixed at upstream's defaults.
 */
public final class ETFConfig {
    public static final ConfigSpec SPEC;
    private static final ConfigSpec.BooleanValue RANDOM;
    private static final ConfigSpec.BooleanValue EMISSIVE;
    private static final ConfigSpec.BooleanValue BLINKING;
    private static final ConfigSpec.EnumValue<UpdateFrequency> UPDATE_FREQUENCY;
    private static final ConfigSpec.EnumValue<EmissiveRenderModes> EMISSIVE_MODE;
    private static final ConfigSpec.BooleanValue LOG_TEXTURES;

    static {
        ConfigSpec.Builder b = new ConfigSpec.Builder();
        RANDOM = b.comment("Random and conditional entity textures from resource packs (OptiFine format).").define("randomTextures", true);
        EMISSIVE = b.comment("Emissive (glowing) entity textures from resource packs, e.g. zombie_e.png.").define("emissiveTextures", true);
        BLINKING = b.comment("Blinking entity textures from resource packs, e.g. villager_blink.png.").define("blinkingTextures", true);
        UPDATE_FREQUENCY = b.comment("How often an entity's texture rules are checked again (rules such as health or name can change).")
                .defineEnum("updateFrequency", UpdateFrequency.Fast);
        EMISSIVE_MODE = b.comment("DULL shades emissive textures like the entity at full light; BRIGHT draws them unshaded.")
                .defineEnum("emissiveMode", EmissiveRenderModes.DULL);
        LOG_TEXTURES = b.comment("Log each texture's variants the first time it is seen (for pack makers).").define("logTextureSetup", false);
        SPEC = b.build();
    }

    public static final ETFConfig INSTANCE = new ETFConfig();

    public final boolean optifine_allowWeirdSkipsInTrueRandom = true;
    public final boolean optifine_preventBaseTextureInOptifineDirectory = true;
    public final double advanced_IncreaseCacheSizeModifier = 1.0;
    public final boolean alwaysCheckVanillaEmissiveSuffix = true;

    private ETFConfig() {}

    public boolean randomTextures() {
        return RANDOM.getAsBoolean();
    }

    public boolean canDoEmissiveTextures() {
        return EMISSIVE.getAsBoolean();
    }

    public boolean blinkingTextures() {
        return BLINKING.getAsBoolean();
    }

    public UpdateFrequency textureUpdateFrequency() {
        return UPDATE_FREQUENCY.get();
    }

    public EmissiveRenderModes getEmissiveRenderMode() {
        return EMISSIVE_MODE.get();
    }

    public boolean logTextureDataInitialization() {
        return LOG_TEXTURES.getAsBoolean();
    }

    /** Upstream lets players switch single properties off; here every property is on. */
    public boolean isPropertyDisabled(RandomProperties.RandomPropertyFactory property) {
        return false;
    }

    /** Whether a property is checked again after an entity is first seen: spawn-locked ones (biome, height...) are not, as in OptiFine. */
    public boolean canPropertyUpdate(RandomProperties.RandomPropertyFactory property) {
        return property.updatesOverTime();
    }

    public enum UpdateFrequency {
        Never(-1), Slow(80), Average(20), Fast(5), Instant(1);

        private final int delay;

        UpdateFrequency(int delay) {
            this.delay = delay;
        }

        public int getDelay() {
            return delay;
        }
    }

    public enum EmissiveRenderModes {
        DULL, BRIGHT
    }
}
