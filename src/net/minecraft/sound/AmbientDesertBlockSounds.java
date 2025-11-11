/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.sound;

import net.minecraft.block.BlockState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;

public class AmbientDesertBlockSounds {
    private static final int IDLE_SOUND_CHANCE = 1600;
    private static final int WIND_SOUND_CHANCE = 10000;
    private static final int REQUIRED_CHECK_DIRECTIONS = 3;
    private static final int DISTANCE_TO_CHECK = 8;

    public static void tryPlayAmbientSounds(BlockState state, World world, BlockPos pos, Random random) {
        if (!state.isIn(BlockTags.PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS) || !world.isSkyVisible(pos.up())) {
            return;
        }
        if (random.nextInt(1600) == 0 && AmbientDesertBlockSounds.shouldPlayAmbientSoundAt(world, pos)) {
            world.playSoundClient(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.BLOCK_SAND_IDLE, SoundCategory.AMBIENT, 1.0f, 1.0f, false);
        }
        if (random.nextInt(10000) == 0 && AmbientDesertBlockSounds.shouldPlayWindSoundIn(world.getBiome(pos)) && AmbientDesertBlockSounds.shouldPlayAmbientSoundAt(world, pos)) {
            world.playSoundClient(SoundEvents.BLOCK_SAND_WIND, SoundCategory.AMBIENT, 1.0f, 1.0f);
        }
    }

    private static boolean shouldPlayWindSoundIn(RegistryEntry<Biome> biome) {
        return biome.matchesKey(BiomeKeys.DESERT) || biome.isIn(BiomeTags.IS_BADLANDS);
    }

    private static boolean shouldPlayAmbientSoundAt(World world, BlockPos pos) {
        int i = 0;
        for (Direction lv : Direction.Type.HORIZONTAL) {
            BlockPos lv2 = pos.offset(lv, 8);
            BlockState lv3 = world.getBlockState(lv2.withY(world.getTopY(Heightmap.Type.WORLD_SURFACE, lv2) - 1));
            if (!lv3.isIn(BlockTags.PLAYS_AMBIENT_DESERT_BLOCK_SOUNDS) || ++i < 3) continue;
            return true;
        }
        return false;
    }
}

