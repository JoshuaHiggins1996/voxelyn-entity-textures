package net.voxelyn.entitytextures.features;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackResources;
import net.minecraft.world.entity.LivingEntity;
import net.voxelyn.entitytextures.ETF;
import net.voxelyn.entitytextures.features.state.ETFEntityRenderState;
import net.voxelyn.entitytextures.features.state.ETFState;
import net.voxelyn.entitytextures.features.state.LiveState;
import net.voxelyn.entitytextures.features.texture_handlers.ETFDirectory;
import net.voxelyn.entitytextures.features.texture_handlers.ETFTexture;
import net.voxelyn.entitytextures.features.texture_handlers.ETFTextureVariator;
import net.voxelyn.entitytextures.utils.ETFLruCache;
import net.voxelyn.entitytextures.utils.ETFUtils2;
import org.jspecify.annotations.Nullable;

/**
 * Everything known about the loaded resource packs' entity textures: one instance per resource load, thrown away on
 * reload ({@link #resetInstance}). Render thread only.
 *
 * <p>Derived from Entity Texture Features' {@code ETFManager} (LGPL-3.0, see NOTICE.md): the caches, pack order and
 * emissive suffix reading are upstream's. The lookup entry points ({@link #variantOf}, {@link #emissiveOf}) are
 * written for the Voxelyn texture resolver and overlay hooks; player skin textures, debug printouts, render layer
 * overrides and the special properties ({@code vanillaBrightnessOverride}, {@code suppressParticles}) are left out.
 */
public final class ETFManager {
    private static ETFManager manager;

    public final Set<String> EMISSIVE_SUFFIX_LIST = new HashSet<>();
    public final ArrayList<String> KNOWN_RESOURCEPACK_ORDER = new ArrayList<>();
    /** Every texture seen, by its own (variant) identifier. */
    public final HashMap<Identifier, ETFTexture> ETF_TEXTURE_CACHE = new HashMap<>();
    public final ETFLruCache.UUIDInteger LAST_SUFFIX_OF_ENTITY = new ETFLruCache.UUIDInteger();
    public final ETFLruCache.UUIDInteger LAST_RULE_INDEX_OF_ENTITY = new ETFLruCache.UUIDInteger();
    public final HashMap<Identifier, ETFDirectory> ETF_DIRECTORY_CACHE = new HashMap<>();
    private final HashMap<Identifier, ETFTextureVariator> VARIATOR_MAP = new HashMap<>();
    /** Textures this mod handed out (variants, blink frames): never varied again. */
    private final Set<Identifier> OUTPUTS = new HashSet<>();
    /** What a drawn texture's emissive overlay is; {@link #NONE} when it has none. */
    private final HashMap<Identifier, Identifier> EMISSIVE_OF = new HashMap<>();
    private static final Identifier NONE = Identifier.fromNamespaceAndPath(ETF.MOD_ID, "none");

    /** Where a texture lookup comes from. */
    public enum TextureSource {
        ENTITY, BLOCK_ENTITY, ENTITY_FEATURE
    }

    private ETFManager() {
        for (PackResources pack : Minecraft.getInstance().getResourceManager().listPacks().toList()) {
            KNOWN_RESOURCEPACK_ORDER.add(pack.packId());
        }
        try {
            List<Properties> props = new ArrayList<>();
            String[] paths = {"optifine/emissive.properties", "textures/emissive.properties", "etf/emissive.properties"};
            for (String path : paths) {
                // retrieve all layered resources
                var prop = ETFUtils2.readAndReturnAllLayeredPropertiesElseNull(ETFUtils2.res(path));
                if (prop != null)
                    props.addAll(prop);
            }
            for (Properties prop : props) {
                // not an optifine property that I know of but this has come up in a few packs, so I am supporting it
                String[] keys = {"entities.suffix.emissive", "suffix.emissive"};
                for (String key : keys) {
                    String value = prop.getProperty(key);
                    if (value != null) EMISSIVE_SUFFIX_LIST.add(value);
                }
            }
            if (ETF.config().getConfig().alwaysCheckVanillaEmissiveSuffix) {
                EMISSIVE_SUFFIX_LIST.add("_e");
            }
            if (EMISSIVE_SUFFIX_LIST.isEmpty()) {
                EMISSIVE_SUFFIX_LIST.add("_e");
            }
            ETFUtils2.logMessage("emissive suffixes loaded: " + EMISSIVE_SUFFIX_LIST);
        } catch (Exception e) {
            ETFUtils2.logError("emissive suffixes could not be read: default emissive suffix '_e' used");
            EMISSIVE_SUFFIX_LIST.add("_e");
        }
    }

    public static ETFManager getInstance() {
        if (manager == null)
            manager = new ETFManager();
        return manager;
    }

    public static void resetInstance() {
        manager = null;
    }

    /** Upstream reads extra keys of a properties file here; none of them are supported in this fork yet. */
    public void grabSpecialProperties(Properties props, Identifier texture, @Nullable ETFEntityRenderState entity) {
    }

    public ETFTexture getETFTextureNoVariation(Identifier identifier) {
        ETFTexture texture = ETF_TEXTURE_CACHE.get(identifier);
        if (texture == null) {
            texture = new ETFTexture(identifier);
            ETF_TEXTURE_CACHE.put(identifier, texture);
        }
        return texture;
    }

    /**
     * The texture to draw in place of {@code texture} for this entity, or null to keep it.
     *
     * @param feature true for a layer's texture, false for the model's base texture
     */
    public @Nullable Identifier variantOf(Identifier texture, LiveState entity, boolean feature) {
        if (OUTPUTS.contains(texture) || !texture.getPath().endsWith(".png")) {
            return null;
        }
        ETFTexture chosen;
        if (ETF.config().getConfig().randomTextures()) {
            ETFTextureVariator variator = VARIATOR_MAP.get(texture);
            if (variator == null) {
                variator = ETFTextureVariator.of(texture);
                VARIATOR_MAP.put(texture, variator);
                if (ETF.config().getConfig().logTextureDataInitialization()) {
                    ETFUtils2.logMessage(texture + " was first asked for as " + (feature ? "a layer's texture" : "a base texture"));
                }
            }
            ETFState.mount(entity, feature);
            try {
                chosen = variator.getVariantOf(entity);
            } finally {
                ETFState.unMount();
            }
        } else {
            chosen = getETFTextureNoVariation(texture);
        }
        Identifier drawn = chosen.thisIdentifier;
        if (chosen.doesBlink() && ETF.config().getConfig().blinkingTextures()) {
            drawn = chosen.textureFor(blinkPhase(entity));
        }
        if (chosen.isEmissive()) {
            Identifier emissive = chosen.emissiveFor(drawn);
            EMISSIVE_OF.put(drawn, emissive == null ? NONE : emissive);
        }
        if (drawn.equals(texture)) {
            return null;
        }
        OUTPUTS.add(drawn);
        return drawn;
    }

    /** The emissive overlay of a texture being drawn, or null. Textures no entity lookup has seen are checked once. */
    public @Nullable Identifier emissiveOf(Identifier drawn) {
        Identifier emissive = EMISSIVE_OF.get(drawn);
        if (emissive == null) {
            ETFTexture texture = drawn.getPath().endsWith(".png") ? getETFTextureNoVariation(drawn) : null;
            Identifier found = texture == null ? null : texture.emissiveFor(drawn);
            emissive = found == null ? NONE : found;
            EMISSIVE_OF.put(drawn, emissive);
        }
        return emissive == NONE ? null : emissive;
    }

    /** 0 open, 1 closed, 2 half closed: a short blink every few seconds, offset per entity; sleeping mobs keep their eyes closed. */
    private static int blinkPhase(LiveState entity) {
        if (!(entity.entity() instanceof LivingEntity living) || living.level() == null) {
            return 0;
        }
        if (living.isSleeping()) {
            return 1;
        }
        UUID id = living.getUUID();
        long time = living.level().getGameTime() + Math.abs(id.hashCode() % 2000);
        long inCycle = time % 150;
        if (inCycle == 0 || inCycle == 4) return 2;
        return inCycle < 4 ? 1 : 0;
    }
}
