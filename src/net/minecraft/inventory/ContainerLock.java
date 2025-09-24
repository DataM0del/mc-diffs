/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.inventory;

import com.mojang.serialization.Codec;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.predicate.item.ItemPredicate;
import net.minecraft.registry.RegistryWrapper;

public record ContainerLock(ItemPredicate predicate) {
    public static final ContainerLock EMPTY = new ContainerLock(ItemPredicate.Builder.create().build());
    public static final Codec<ContainerLock> CODEC = ItemPredicate.CODEC.xmap(ContainerLock::new, ContainerLock::predicate);
    public static final String LOCK_KEY = "lock";

    public boolean canOpen(ItemStack stack) {
        return this.predicate.test(stack);
    }

    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        if (this != EMPTY) {
            nbt.put(LOCK_KEY, CODEC, registries.getOps(NbtOps.INSTANCE), this);
        }
    }

    public static ContainerLock fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        return nbt.get(LOCK_KEY, CODEC, registries.getOps(NbtOps.INSTANCE)).orElse(EMPTY);
    }
}

