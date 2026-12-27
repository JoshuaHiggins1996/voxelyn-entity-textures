package net.voxelyn.entitytextures.features.texture_handlers;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.utils.ETFUtils2;
import org.jspecify.annotations.Nullable;

/**
 * One texture file and the extra textures a resource pack gives it: an emissive overlay ({@code _e.png}) and blink
 * frames ({@code _blink.png}, {@code _blink2.png}).
 *
 * <p>Derived from Entity Texture Features' {@code ETFTexture} (LGPL-3.0, see NOTICE.md): the file lookups and the
 * "an add-on texture only counts when it comes from the same or a higher pack" rules are upstream's. Left out:
 * enchanted-pixel overlays, patching emissive pixels out of the base image (the overlay is drawn as a second pass of
 * the same geometry, which doesn't z-fight), player skin features, and the render calls (the Voxelyn overlay hook
 * draws instead).
 */
public final class ETFTexture {
    public final Identifier thisIdentifier;
    private @Nullable Identifier emissiveIdentifier;
    private @Nullable Identifier emissiveBlinkIdentifier;
    private @Nullable Identifier emissiveBlink2Identifier;
    private @Nullable Identifier blinkIdentifier;
    private @Nullable Identifier blink2Identifier;

    public ETFTexture(Identifier identifier) {
        this.thisIdentifier = identifier;
        if (!identifier.getPath().endsWith(".png")) {
            return;
        }
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();
        Optional<Resource> baseResource = resourceManager.getResource(identifier);
        setupBlinking(resourceManager, baseResource);
        setupEmissives(resourceManager, baseResource);
    }

    private void setupBlinking(ResourceManager resourceManager, Optional<Resource> baseResource) {
        if (baseResource.isEmpty()) return;
        Identifier blinkId = ETFUtils2.replaceIdentifier(thisIdentifier, ".png", "_blink.png");
        Optional<Resource> blinkResource = resourceManager.getResource(blinkId);
        if (blinkResource.isEmpty()) return;
        String blinkPack = blinkResource.get().sourcePackId();
        if (!blinkPack.equals(ETFUtils2.returnNameOfHighestPackFromTheseTwo(blinkPack, baseResource.get().sourcePackId()))) return;
        blinkIdentifier = blinkId;
        Identifier blink2Id = ETFUtils2.replaceIdentifier(thisIdentifier, ".png", "_blink2.png");
        Optional<Resource> blink2Resource = resourceManager.getResource(blink2Id);
        if (blink2Resource.isPresent() && blinkPack.equals(blink2Resource.get().sourcePackId())) {
            blink2Identifier = blink2Id;
        }
    }

    private void setupEmissives(ResourceManager resourceManager, Optional<Resource> baseResource) {
        if (baseResource.isEmpty()) return;

        for (String suffix : ETFManager.getInstance().EMISSIVE_SUFFIX_LIST) {

            Identifier emissiveId = ETFUtils2.replaceIdentifier(thisIdentifier, ".png", suffix + ".png");
            Optional<Resource> emissiveResource = resourceManager.getResource(emissiveId);
            if (emissiveResource.isEmpty()) continue;

            String emissivePack = emissiveResource.get().sourcePackId();
            if (!emissivePack.equals(ETFUtils2.returnNameOfHighestPackFromTheseTwo(emissivePack, baseResource.get().sourcePackId())))
                continue;

            emissiveIdentifier = emissiveId;

            Identifier blinkId = ETFUtils2.replaceIdentifier(thisIdentifier, ".png", "_blink" + suffix + ".png");
            Optional<Resource> blinkResource = resourceManager.getResource(blinkId);
            if (blinkResource.isPresent() && emissivePack.equals(blinkResource.get().sourcePackId())) {
                emissiveBlinkIdentifier = blinkId;

                Identifier blink2Id = ETFUtils2.replaceIdentifier(thisIdentifier, ".png", "_blink2" + suffix + ".png");
                Optional<Resource> blink2Resource = resourceManager.getResource(blink2Id);
                if (blink2Resource.isPresent() && emissivePack.equals(blink2Resource.get().sourcePackId())) {
                    emissiveBlink2Identifier = blink2Id;
                }
            }
            break;
        }
    }

    public boolean isEmissive() {
        return emissiveIdentifier != null;
    }

    public boolean doesBlink() {
        return blinkIdentifier != null;
    }

    /** The texture to draw for a blink phase: 0 eyes open, 1 closed, 2 half closed (falls back to closed, then open). */
    public Identifier textureFor(int blinkPhase) {
        if (blinkPhase == 1 && blinkIdentifier != null) return blinkIdentifier;
        if (blinkPhase == 2 && blinkIdentifier != null) return blink2Identifier != null ? blink2Identifier : blinkIdentifier;
        return thisIdentifier;
    }

    /** The emissive overlay for the texture {@link #textureFor} returned, or null. */
    public @Nullable Identifier emissiveFor(Identifier drawn) {
        if (drawn.equals(blinkIdentifier)) return emissiveBlinkIdentifier != null ? emissiveBlinkIdentifier : emissiveIdentifier;
        if (drawn.equals(blink2Identifier)) return emissiveBlink2Identifier != null ? emissiveBlink2Identifier : emissiveIdentifier;
        return emissiveIdentifier;
    }

    @Override
    public String toString() {
        return "[" + thisIdentifier + ", emissive=" + isEmissive() + ", blinks=" + doesBlink() + "]";
    }
}
