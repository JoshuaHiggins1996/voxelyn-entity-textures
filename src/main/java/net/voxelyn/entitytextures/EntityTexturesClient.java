package net.voxelyn.entitytextures;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.voxelyn.api.client.ClientContext;
import net.voxelyn.api.client.ClientModInitializer;
import net.voxelyn.api.client.render.RenderStateKey;
import net.voxelyn.api.client.render.entity.EntityRendering;
import net.voxelyn.api.client.render.entity.EntityTextures;
import net.voxelyn.api.client.render.entity.RenderSubject;
import net.voxelyn.api.data.ReloadContext;
import net.voxelyn.api.data.ReloadListener;
import net.voxelyn.entitytextures.config.ETFConfig;
import net.voxelyn.entitytextures.features.ETFManager;
import net.voxelyn.entitytextures.features.state.LiveState;

/**
 * Client entry point: connects the texture rules to Voxelyn's entity texture hooks. Written for Voxelyn Entity
 * Textures; it replaces the roughly sixty Mixin classes Entity Texture Features uses to do the same on Fabric and
 * Forge (see README.md, "How it hooks the game").
 */
public final class EntityTexturesClient implements ClientModInitializer {
    /** The live entity or block entity behind a render state, set in the extract phase. */
    static RenderStateKey<LiveState> STATE;

    private static final Map<Entity, LiveState> ENTITIES = new WeakHashMap<>();
    private static final Map<BlockEntity, LiveState> BLOCK_ENTITIES = new WeakHashMap<>();

    @Override
    public void onInitializeClient(ClientContext ctx) {
        EntityRendering rendering = ctx.entityRendering();
        EntityTextures textures = ctx.entityTextures();
        STATE = rendering.renderStateKey(Identifier.fromNamespaceAndPath(ETF.MOD_ID, "state"));
        rendering.renderStateData(STATE, Entity.class, (entity, partialTick) -> ENTITIES.computeIfAbsent(entity, LiveState::new));
        textures.blockEntityStateData(STATE, BlockEntity.class,
                (blockEntity, partialTick) -> BLOCK_ENTITIES.computeIfAbsent(blockEntity, LiveState::new));
        textures.resolver(EntityTexturesClient::resolve);
        textures.overlay((subject, texture, renderType, passes) -> {
            ETFConfig config = ETF.config().getConfig();
            if (!config.canDoEmissiveTextures() || subject.get(STATE) == null) {
                return;
            }
            Identifier emissive = ETFManager.getInstance().emissiveOf(texture);
            if (emissive != null) {
                passes.add(config.getEmissiveRenderMode() == ETFConfig.EmissiveRenderModes.BRIGHT
                        ? RenderTypes.beaconBeam(emissive, true)
                        : RenderTypes.entityTranslucentEmissive(emissive), LightCoordsUtil.FULL_BRIGHT);
            }
        });
        ctx.resourceReloadListener(Identifier.fromNamespaceAndPath(ETF.MOD_ID, "textures"), new ReloadListener<Object>() {
            @Override
            public Object prepare(ReloadContext context) {
                return "";
            }

            @Override
            public void apply(Object prepared, ReloadContext context) {
                ETFManager.resetInstance(); // rules and textures are read again, lazily, as entities are drawn
                ETF.LOGGER.info("Resource packs reloaded: entity texture rules will be read again");
            }
        });
    }

    private static Identifier resolve(RenderSubject subject, Identifier texture) {
        LiveState state = subject.get(STATE);
        if (state == null) {
            return null;
        }
        Object vanilla = subject.entity() != null ? subject.entity() : subject.blockEntity();
        state.attachedTo = vanilla;
        // Voxelyn says whether the texture is the model's own or one of its layers' ("features" upstream).
        boolean feature = subject.layer();
        return ETFManager.getInstance().variantOf(texture, state, feature);
    }
}
