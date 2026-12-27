package net.voxelyn.entitytextures.features.state;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;
import net.voxelyn.entitytextures.ETF;
import net.voxelyn.entitytextures.utils.ETFUtils2;
import org.jspecify.annotations.Nullable;

/**
 * {@link ETFEntityRenderState} over the live entity or block entity, made in the extract phase and carried to the
 * submit phase on the vanilla render state (a Voxelyn {@code RenderStateKey}).
 *
 * <p>Written for Voxelyn Entity Textures. The answers follow Entity Texture Features' {@code MixinEntity},
 * {@code MixinBlockEntity} and {@code ETFEntityRenderStateViaReference} (LGPL-3.0, see NOTICE.md), which put the
 * same methods on the game classes with Mixin; this is a plain wrapper instead.
 */
public final class LiveState implements ETFEntityRenderState {
    private static final CompoundTag NO_NBT = new CompoundTag();

    private final @Nullable Entity entity;
    private final @Nullable BlockEntity blockEntity;
    private @Nullable UUID uuid;
    private @Nullable CompoundTag nbt;
    private long nbtTime = Long.MIN_VALUE;
    /** True once the base texture of this submit was resolved; later lookups are layers ("features"). */
    /** The vanilla state this was last attached to; a different one means a new submit. */
    public @Nullable Object attachedTo;

    public LiveState(Entity entity) {
        this.entity = entity;
        this.blockEntity = null;
    }

    public LiveState(BlockEntity blockEntity) {
        this.entity = null;
        this.blockEntity = blockEntity;
    }

    @Override
    public UUID uuid() {
        if (entity != null) {
            return entity.getUUID();
        }
        if (uuid == null) {
            // Stable per position, block entity type and dimension, as upstream's ETFApi.getUUIDForBlockEntity intends.
            BlockPos pos = blockEntity.getBlockPos();
            long most = pos.asLong();
            long least = 31L * blockEntity.getType().hashCode() + (blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().dimension().identifier().hashCode());
            uuid = new UUID(most, least);
        }
        return uuid;
    }

    @Override
    public boolean canRenderBright() {
        return entity instanceof Player;
    }

    @Override
    public boolean isBlockEntity() {
        return blockEntity != null;
    }

    @Override
    public @Nullable EntityType<?> entityType() {
        return entity == null ? null : entity.getType();
    }

    @Override
    public Level world() {
        return entity != null ? entity.level() : blockEntity.getLevel();
    }

    @Override
    public BlockPos blockPos() {
        return entity != null ? entity.blockPosition() : blockEntity.getBlockPos();
    }

    @Override
    public int optifineId() {
        if (entity != null) {
            return (int) (entity.getUUID().getLeastSignificantBits() & 0x7FFFFFFFL);
        }
        BlockPos pos = blockEntity.getBlockPos();
        int hash = ETFUtils2.optifineHashing(37);
        hash = ETFUtils2.optifineHashing(hash + pos.getX());
        hash = ETFUtils2.optifineHashing(hash + pos.getZ());
        return ETFUtils2.optifineHashing(hash + pos.getY());
    }

    @Override
    public int optifineVehicleId() {
        if (entity != null && entity.getVehicle() != null) {
            return (int) (entity.getVehicle().getUUID().getLeastSignificantBits() & 0x7FFFFFFFL);
        }
        return optifineId();
    }

    @Override
    public int blockY() {
        return blockPos().getY();
    }

    @Override
    public CompoundTag nbt() {
        Level level = world();
        long time = level == null ? 0 : level.getGameTime();
        if (nbt == null || time != nbtTime) {
            nbtTime = time;
            try {
                if (entity != null) {
                    CompoundTag tag = NbtPredicate.getEntityTagToCompare(entity);
                    if (!tag.contains("id")) {
                        tag.putString("id", EntityType.getKey(entity.getType()).toString());
                    }
                    nbt = tag;
                } else {
                    nbt = level == null ? NO_NBT : blockEntity.saveWithFullMetadata(level.registryAccess());
                }
            } catch (RuntimeException e) {
                nbt = NO_NBT;
            }
        }
        return nbt;
    }

    @Override
    public boolean hasCustomName() {
        if (entity != null) {
            return entity.hasCustomName();
        }
        return blockEntity instanceof Nameable nameable && nameable.hasCustomName();
    }

    @Override
    public Component customName() {
        if (entity != null) {
            return entity.getCustomName();
        }
        return blockEntity instanceof Nameable nameable ? nameable.getCustomName() : null;
    }

    @Override
    public Team scoreboardTeam() {
        return entity == null ? null : entity.getTeam();
    }

    @Override
    public Iterable<ItemStack> itemsEquipped() {
        return items(null);
    }

    @Override
    public Iterable<ItemStack> handItems() {
        return items(Boolean.TRUE);
    }

    @Override
    public Iterable<ItemStack> armorItems() {
        return items(Boolean.FALSE);
    }

    /** null: every slot; TRUE: hands; FALSE: armour. Null when this isn't a living entity, as upstream. */
    private @Nullable Iterable<ItemStack> items(@Nullable Boolean hands) {
        if (!(entity instanceof LivingEntity alive)) {
            return null;
        }
        List<ItemStack> list = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            boolean hand = slot.getType() == EquipmentSlot.Type.HAND;
            boolean armour = slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR || slot.getType() == EquipmentSlot.Type.ANIMAL_ARMOR;
            if (hands == null || (hands ? hand : armour)) {
                list.add(alive.getItemBySlot(slot));
            }
        }
        return list;
    }

    @Override
    public Vec3 velocity() {
        return entity == null ? Vec3.ZERO : entity.getDeltaMovement();
    }

    @Override
    public String entityKey() {
        if (entity != null) {
            return entity.getType().getDescriptionId();
        }
        return String.valueOf(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()));
    }

    @Override
    public Object entity() {
        return entity != null ? entity : blockEntity;
    }

    @Override
    public boolean isPlayer() {
        return entity instanceof Avatar;
    }

    @Override
    public boolean isClientPlayer() {
        return entity != null && entity == Minecraft.getInstance().player;
    }

    @Override
    public @Nullable EntityRenderState vanillaState() {
        return attachedTo instanceof EntityRenderState s ? s : null;
    }

    @Override
    public @Nullable BlockEntityRenderState vanillaBlockState() {
        return attachedTo instanceof BlockEntityRenderState s ? s : null;
    }

    @Override
    public float distanceTo(Entity other) {
        if (entity != null) {
            return entity.distanceTo(other);
        }
        return (float) Math.sqrt(other.distanceToSqr(Vec3.atCenterOf(blockEntity.getBlockPos())));
    }

    @Override
    public CompoundTag cacheEntityNBTForState(UUID entityUUID, Supplier<CompoundTag> computeNBT) {
        return nbt();
    }

    @Override
    public String toString() {
        return "LiveState[" + (entity != null ? entity : blockEntity) + "]";
    }
}
