/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.entity;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntityAttachS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public interface Leashable {
    public static final String LEASH_NBT_KEY = "leash";
    public static final double MAX_LEASH_LENGTH = 10.0;
    public static final double SHORT_LEASH_LENGTH = 6.0;

    @Nullable
    public LeashData getLeashData();

    public void setLeashData(@Nullable LeashData var1);

    default public boolean isLeashed() {
        return this.getLeashData() != null && this.getLeashData().leashHolder != null;
    }

    default public boolean mightBeLeashed() {
        return this.getLeashData() != null;
    }

    default public boolean canLeashAttachTo() {
        return this.canBeLeashed() && !this.isLeashed();
    }

    default public boolean canBeLeashed() {
        return true;
    }

    default public void setUnresolvedLeashHolderId(int unresolvedLeashHolderId) {
        this.setLeashData(new LeashData(unresolvedLeashHolderId));
        Leashable.detachLeash((Entity)((Object)this), false, false);
    }

    default public void readLeashDataFromNbt(NbtCompound nbt) {
        LeashData lv = nbt.get(LEASH_NBT_KEY, LeashData.CODEC).orElse(null);
        if (this.getLeashData() != null && lv == null) {
            this.detachLeashWithoutDrop();
        }
        this.setLeashData(lv);
    }

    default public void writeLeashDataToNbt(NbtCompound nbt, @Nullable LeashData leashData) {
        nbt.putNullable(LEASH_NBT_KEY, LeashData.CODEC, leashData);
    }

    private static <E extends Entity> void resolveLeashData(E entity, LeashData leashData) {
        World world;
        if (leashData.unresolvedLeashData != null && (world = entity.getWorld()) instanceof ServerWorld) {
            ServerWorld lv = (ServerWorld)world;
            Optional<UUID> optional = leashData.unresolvedLeashData.left();
            Optional<BlockPos> optional2 = leashData.unresolvedLeashData.right();
            if (optional.isPresent()) {
                Entity lv2 = lv.getEntity(optional.get());
                if (lv2 != null) {
                    Leashable.attachLeash(entity, lv2, true);
                    return;
                }
            } else if (optional2.isPresent()) {
                Leashable.attachLeash(entity, LeashKnotEntity.getOrCreate(lv, optional2.get()), true);
                return;
            }
            if (entity.age > 100) {
                entity.dropItem(lv, Items.LEAD);
                ((Leashable)((Object)entity)).setLeashData(null);
            }
        }
    }

    default public void detachLeash() {
        Leashable.detachLeash((Entity)((Object)this), true, true);
    }

    default public void detachLeashWithoutDrop() {
        Leashable.detachLeash((Entity)((Object)this), true, false);
    }

    default public void onLeashRemoved() {
    }

    private static <E extends Entity> void detachLeash(E entity, boolean sendPacket, boolean dropItem) {
        LeashData lv = ((Leashable)((Object)entity)).getLeashData();
        if (lv != null && lv.leashHolder != null) {
            ((Leashable)((Object)entity)).setLeashData(null);
            ((Leashable)((Object)entity)).onLeashRemoved();
            World world = entity.getWorld();
            if (world instanceof ServerWorld) {
                ServerWorld lv2 = (ServerWorld)world;
                if (dropItem) {
                    entity.dropItem(lv2, Items.LEAD);
                }
                if (sendPacket) {
                    lv2.getChunkManager().sendToOtherNearbyPlayers(entity, new EntityAttachS2CPacket(entity, null));
                }
            }
        }
    }

    public static <E extends Entity> void tickLeash(ServerWorld world, E entity) {
        Entity lv2;
        LeashData lv = ((Leashable)((Object)entity)).getLeashData();
        if (lv != null && lv.unresolvedLeashData != null) {
            Leashable.resolveLeashData(entity, lv);
        }
        if (lv == null || lv.leashHolder == null) {
            return;
        }
        if (!entity.isAlive() || !lv.leashHolder.isAlive()) {
            if (world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
                ((Leashable)((Object)entity)).detachLeash();
            } else {
                ((Leashable)((Object)entity)).detachLeashWithoutDrop();
            }
        }
        if ((lv2 = ((Leashable)((Object)entity)).getLeashHolder()) != null && lv2.getWorld() == entity.getWorld()) {
            float f = entity.distanceTo(lv2);
            if (!((Leashable)((Object)entity)).beforeLeashTick(lv2, f)) {
                return;
            }
            if ((double)f > 10.0) {
                ((Leashable)((Object)entity)).breakLongLeash();
            } else if ((double)f > 6.0) {
                ((Leashable)((Object)entity)).applyLeashElasticity(lv2, f);
                entity.limitFallDistance();
            } else {
                ((Leashable)((Object)entity)).onShortLeashTick(lv2);
            }
        }
    }

    default public boolean beforeLeashTick(Entity leashHolder, float distance) {
        return true;
    }

    default public void breakLongLeash() {
        this.detachLeash();
    }

    default public void onShortLeashTick(Entity entity) {
    }

    default public void applyLeashElasticity(Entity leashHolder, float distance) {
        Leashable.applyLeashElasticity((Entity)((Object)this), leashHolder, distance);
    }

    private static <E extends Entity> void applyLeashElasticity(E entity, Entity leashHolder, float distance) {
        double d = (leashHolder.getX() - entity.getX()) / (double)distance;
        double e = (leashHolder.getY() - entity.getY()) / (double)distance;
        double g = (leashHolder.getZ() - entity.getZ()) / (double)distance;
        entity.setVelocity(entity.getVelocity().add(Math.copySign(d * d * 0.4, d), Math.copySign(e * e * 0.4, e), Math.copySign(g * g * 0.4, g)));
    }

    default public void attachLeash(Entity leashHolder, boolean sendPacket) {
        Leashable.attachLeash((Entity)((Object)this), leashHolder, sendPacket);
    }

    private static <E extends Entity> void attachLeash(E entity, Entity leashHolder, boolean sendPacket) {
        World world;
        LeashData lv = ((Leashable)((Object)entity)).getLeashData();
        if (lv == null) {
            lv = new LeashData(leashHolder);
            ((Leashable)((Object)entity)).setLeashData(lv);
        } else {
            lv.setLeashHolder(leashHolder);
        }
        if (sendPacket && (world = entity.getWorld()) instanceof ServerWorld) {
            ServerWorld lv2 = (ServerWorld)world;
            lv2.getChunkManager().sendToOtherNearbyPlayers(entity, new EntityAttachS2CPacket(entity, leashHolder));
        }
        if (entity.hasVehicle()) {
            entity.stopRiding();
        }
    }

    @Nullable
    default public Entity getLeashHolder() {
        return Leashable.getLeashHolder((Entity)((Object)this));
    }

    @Nullable
    private static <E extends Entity> Entity getLeashHolder(E entity) {
        Entity entity2;
        LeashData lv = ((Leashable)((Object)entity)).getLeashData();
        if (lv == null) {
            return null;
        }
        if (lv.unresolvedLeashHolderId != 0 && entity.getWorld().isClient && (entity2 = entity.getWorld().getEntityById(lv.unresolvedLeashHolderId)) instanceof Entity) {
            Entity lv2 = entity2;
            lv.setLeashHolder(lv2);
        }
        return lv.leashHolder;
    }

    public static final class LeashData {
        public static final Codec<LeashData> CODEC = Codec.xor(((MapCodec)Uuids.INT_STREAM_CODEC.fieldOf("UUID")).codec(), BlockPos.CODEC).xmap(LeashData::new, data -> {
            Entity lv = data.leashHolder;
            if (lv instanceof LeashKnotEntity) {
                LeashKnotEntity lv2 = (LeashKnotEntity)lv;
                return Either.right(lv2.getAttachedBlockPos());
            }
            if (data.leashHolder != null) {
                return Either.left(data.leashHolder.getUuid());
            }
            return Objects.requireNonNull(data.unresolvedLeashData, "Invalid LeashData had no attachment");
        });
        int unresolvedLeashHolderId;
        @Nullable
        public Entity leashHolder;
        @Nullable
        public Either<UUID, BlockPos> unresolvedLeashData;

        private LeashData(Either<UUID, BlockPos> unresolvedLeashData) {
            this.unresolvedLeashData = unresolvedLeashData;
        }

        LeashData(Entity leashHolder) {
            this.leashHolder = leashHolder;
        }

        LeashData(int unresolvedLeashHolderId) {
            this.unresolvedLeashHolderId = unresolvedLeashHolderId;
        }

        public void setLeashHolder(Entity leashHolder) {
            this.leashHolder = leashHolder;
            this.unresolvedLeashData = null;
            this.unresolvedLeashHolderId = 0;
        }
    }
}

