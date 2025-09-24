/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.entity.passive;

import java.util.Optional;
import net.minecraft.entity.VariantSelectorProvider;
import net.minecraft.entity.passive.AnimalTemperature;
import net.minecraft.entity.passive.CowVariant;
import net.minecraft.entity.spawn.BiomeSpawnCondition;
import net.minecraft.entity.spawn.SpawnConditionSelectors;
import net.minecraft.entity.spawn.SpawnContext;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.ModelAndTexture;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.biome.Biome;

public class CowVariants {
    public static final RegistryKey<CowVariant> TEMPERATE = CowVariants.of(AnimalTemperature.TEMPERATE);
    public static final RegistryKey<CowVariant> WARM = CowVariants.of(AnimalTemperature.WARM);
    public static final RegistryKey<CowVariant> COLD = CowVariants.of(AnimalTemperature.COLD);
    public static final RegistryKey<CowVariant> DEFAULT = TEMPERATE;

    private static RegistryKey<CowVariant> of(Identifier id) {
        return RegistryKey.of(RegistryKeys.COW_VARIANT, id);
    }

    public static void bootstrap(Registerable<CowVariant> registry) {
        CowVariants.register(registry, TEMPERATE, CowVariant.Model.NORMAL, "temperate_cow", SpawnConditionSelectors.createFallback(0));
        CowVariants.register(registry, WARM, CowVariant.Model.WARM, "warm_cow", BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS);
        CowVariants.register(registry, COLD, CowVariant.Model.COLD, "cold_cow", BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS);
    }

    private static void register(Registerable<CowVariant> registry, RegistryKey<CowVariant> key, CowVariant.Model model, String textureName, TagKey<Biome> biomes) {
        RegistryEntryList.Named<Biome> lv = registry.getRegistryLookup(RegistryKeys.BIOME).getOrThrow(biomes);
        CowVariants.register(registry, key, model, textureName, SpawnConditionSelectors.createSingle(new BiomeSpawnCondition(lv), 1));
    }

    private static void register(Registerable<CowVariant> registry, RegistryKey<CowVariant> key, CowVariant.Model model, String textureName, SpawnConditionSelectors spawnConditions) {
        Identifier lv = Identifier.ofVanilla("entity/cow/" + textureName);
        registry.register(key, new CowVariant(new ModelAndTexture<CowVariant.Model>(model, lv), spawnConditions));
    }

    public static Optional<RegistryEntry.Reference<CowVariant>> select(Random random, DynamicRegistryManager registries, SpawnContext context) {
        return VariantSelectorProvider.select(registries.getOrThrow(RegistryKeys.COW_VARIANT).streamEntries(), RegistryEntry::value, random, context);
    }
}

