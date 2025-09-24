/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.entity;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

public class Variants {
    public static final String VARIANT_NBT_KEY = "variant";

    public static <T> RegistryEntry<T> getOrDefaultOrThrow(DynamicRegistryManager registries, RegistryKey<T> variantKey) {
        RegistryWrapper.Impl lv = registries.getOrThrow(variantKey.getRegistryRef());
        return lv.getOptional(variantKey).or(((Registry)lv)::getDefaultEntry).orElseThrow();
    }

    public static <T> RegistryEntry<T> getDefaultOrThrow(DynamicRegistryManager registries, RegistryKey<? extends Registry<T>> registryRef) {
        return registries.getOrThrow(registryRef).getDefaultEntry().orElseThrow();
    }

    public static <T> void writeVariantToNbt(NbtCompound nbt, RegistryEntry<T> variantEntry) {
        variantEntry.getKey().ifPresent(key -> nbt.put(VARIANT_NBT_KEY, Identifier.CODEC, key.getValue()));
    }

    public static <T> Optional<RegistryEntry<T>> readVariantFromNbt(NbtCompound nbt, DynamicRegistryManager registries, RegistryKey<? extends Registry<T>> registryRef) {
        return nbt.get(VARIANT_NBT_KEY, Identifier.CODEC).map(id -> RegistryKey.of(registryRef, id)).flatMap(registries::getOptionalEntry);
    }
}

