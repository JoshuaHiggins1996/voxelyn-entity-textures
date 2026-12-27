package net.voxelyn.entitytextures;

import java.util.Set;
import java.util.UUID;
import net.minecraft.resources.Identifier;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.features.property_reading.PropertiesRandomProvider;
import net.voxelyn.entitytextures.features.property_reading.TrueRandomProvider;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;
import net.voxelyn.entitytextures.features.state.ETFState;
import net.voxelyn.entitytextures.utils.ETFUtils2;
import org.jspecify.annotations.Nullable;

/**
 * The variant suffix provider contract and its factory.
 *
 * <p>Derived from Entity Texture Features' {@code ETFApi} (LGPL-3.0, see NOTICE.md), cut down to the part this mod
 * uses: upstream's class is a public API for other mods (config access, emissive helpers, custom properties), which
 * this fork does not offer.
 */
public final class ETFApi {
    /** {@code uuid.getLeastSignificantBits() == ETF_SPAWNER_MARKER} marks the small entity shown inside a mob spawner. */
    public static final long ETF_SPAWNER_MARKER = (12345L << 32) + 12345L;

    private ETFApi() {}

    public interface ETFVariantSuffixProvider {

        @Nullable
        static ETFVariantSuffixProvider getVariantProviderOrNull(Identifier propertiesFileIdentifier, Identifier vanillaIdentifier, String... suffixKeyName) {
            //get optifine property provider or null
            PropertiesRandomProvider optifine = PropertiesRandomProvider.of(propertiesFileIdentifier, vanillaIdentifier, suffixKeyName);
            //get true random provider or null
            TrueRandomProvider random = ETFState.onlyRandomizeViaPropertiesFiles ? null
                    : TrueRandomProvider.of(vanillaIdentifier, optifine);

            //try fallback property if null
            if (optifine == null
                    && vanillaIdentifier.getPath().endsWith(".png")
                    && "minecraft".equals(vanillaIdentifier.getNamespace())
                    && vanillaIdentifier.getPath().contains("_")) {
                String vanId = vanillaIdentifier.getPath()
                        .replaceAll("_(tame|angry|nectar|shooting|cold|invulnerable)", "")
                        // eye layers can share the parent's properties, e.g. copper_golem_eyes.png -> copper_golem.properties, like OptiFine
                        .replaceFirst("_eyes\\.png$", ".png");
                Identifier parentIdentifier = ETFUtils2.res(vanId);
                optifine = PropertiesRandomProvider.of(ETFUtils2.res(vanId.replace(".png", ".properties")), parentIdentifier, suffixKeyName);
            }

            if (random == null && optifine == null) {
                //no variation at all
                return null;
            } else if (/*only*/ optifine == null) {
                return random;
            } else if (/*only*/ random == null) {
                //optifine random confirmed
                return optifine;
            } else {
                return optifine.isHigherPackThan(random.getPackName()) ? optifine : random;
            }
        }

        /** @return a boolean confirming if the entity's variant can be updated */
        boolean entityCanUpdate(UUID uuid);

        /** @return all the suffixes mentioned in this OptiFine property file */
        Set<Integer> getAllSuffixes();

        /** @return the amount of rules in this OptiFine property file */
        int size();

        /**
         * @param entityToBeTested the entity to be tested
         * @return the suffix number for this entity. 0 always means the vanilla texture, usually because no rule
         * matched; 1 also means the vanilla (unnumbered) texture.
         */
        int getSuffixForETFEntity(ETFEntityRenderState entityToBeTested);
    }
}
