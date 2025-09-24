/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 */
package net.minecraft.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.sound.AmbientDesertBlockSounds;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public class TerracottaBlock
extends Block {
    public static final MapCodec<TerracottaBlock> CODEC = TerracottaBlock.createCodec(TerracottaBlock::new);

    public MapCodec<TerracottaBlock> getCodec() {
        return CODEC;
    }

    public TerracottaBlock(AbstractBlock.Settings arg) {
        super(arg);
    }

    @Override
    public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
        AmbientDesertBlockSounds.tryPlayAmbientSounds(state, world, pos, random);
    }
}

