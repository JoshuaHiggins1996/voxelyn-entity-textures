package net.voxelyn.entitytextures.features.state;

import org.jspecify.annotations.Nullable;

/**
 * What is being drawn right now. Written for Voxelyn Entity Textures: upstream's {@code ETFState} tracked this with
 * a stack fed by many mixins; here the Voxelyn texture resolver sets it for the length of one lookup.
 */
public final class ETFState {
    private static @Nullable ETFEntityRenderState current;
    /** True while a layer's texture (eyes, saddle, armour), not the model's base texture, is looked up. */
    public static boolean isRenderingFeatures;
    /** Upstream sets this from a setting that limits variation to textures with a properties file. */
    public static final boolean onlyRandomizeViaPropertiesFiles = false;

    private ETFState() {}

    public static @Nullable ETFEntityRenderState state() {
        return current;
    }

    public static void mount(@Nullable ETFEntityRenderState state, boolean feature) {
        current = state;
        isRenderingFeatures = feature;
    }

    public static void unMount() {
        current = null;
        isRenderingFeatures = false;
    }
}
