package net.voxelyn.entitytextures.features.state;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import org.jspecify.annotations.Nullable;

/**
 * What texture rules can ask about the entity or block entity being drawn.
 *
 * <p>Derived from Entity Texture Features' {@code ETFEntityRenderState} (LGPL-3.0, see NOTICE.md): the same
 * questions, minus the parts tied to upstream's mixins (submit data, activation callbacks, the state constructor
 * hook). {@link #entity()} returns the game object itself here, where upstream returned a mixin interface on it.
 */
public interface ETFEntityRenderState {
    UUID uuid();

    boolean canRenderBright();

    boolean isBlockEntity();

    @Nullable EntityType<?> entityType();

    Level world();

    BlockPos blockPos();

    int optifineId();

    int optifineVehicleId();

    int blockY();

    CompoundTag nbt();

    boolean hasCustomName();

    Component customName();

    Team scoreboardTeam();

    Iterable<ItemStack> itemsEquipped();

    Iterable<ItemStack> handItems();

    Iterable<ItemStack> armorItems();

    Vec3 velocity();

    String entityKey();

    /** The live {@link Entity} or {@link net.minecraft.world.level.block.entity.BlockEntity}. */
    Object entity();

    boolean isPlayer();

    boolean isClientPlayer();

    @Nullable EntityRenderState vanillaState();

    @Nullable BlockEntityRenderState vanillaBlockState();

    float distanceTo(Entity entity);

    CompoundTag cacheEntityNBTForState(UUID entityUUID, Supplier<CompoundTag> computeNBT);
}
