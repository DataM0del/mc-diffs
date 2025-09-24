/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.StructureBoxRendering;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.shape.BitSetVoxelSet;
import net.minecraft.util.shape.VoxelSet;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

@Environment(value=EnvType.CLIENT)
public class StructureBlockBlockEntityRenderer<T extends BlockEntity>
implements BlockEntityRenderer<T> {
    public StructureBlockBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    @Override
    public void render(T entity, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, Vec3d cameraPos) {
        if (!MinecraftClient.getInstance().player.isCreativeLevelTwoOp() && !MinecraftClient.getInstance().player.isSpectator()) {
            return;
        }
        StructureBoxRendering.RenderMode lv = ((StructureBoxRendering)entity).getRenderMode();
        if (lv == StructureBoxRendering.RenderMode.NONE) {
            return;
        }
        StructureBoxRendering.StructureBox lv2 = ((StructureBoxRendering)entity).getStructureBox();
        BlockPos lv3 = lv2.localPos();
        Vec3i lv4 = lv2.size();
        if (lv4.getX() < 1 || lv4.getY() < 1 || lv4.getZ() < 1) {
            return;
        }
        float g = 1.0f;
        float h = 0.9f;
        float k = 0.5f;
        VertexConsumer lv5 = vertexConsumers.getBuffer(RenderLayer.getLines());
        BlockPos lv6 = lv3.add(lv4);
        VertexRendering.drawBox(matrices, lv5, lv3.getX(), lv3.getY(), lv3.getZ(), lv6.getX(), lv6.getY(), lv6.getZ(), 0.9f, 0.9f, 0.9f, 1.0f, 0.5f, 0.5f, 0.5f);
        if (lv == StructureBoxRendering.RenderMode.BOX_AND_INVISIBLE_BLOCKS && ((BlockEntity)entity).getWorld() != null) {
            this.renderInvisibleBlocks(entity, ((BlockEntity)entity).getWorld(), lv3, lv4, vertexConsumers, matrices);
        }
    }

    private void renderInvisibleBlocks(T entity, BlockView world, BlockPos pos, Vec3i size, VertexConsumerProvider vertexConsumers, MatrixStack matrices) {
        VertexConsumer lv = vertexConsumers.getBuffer(RenderLayer.getLines());
        BlockPos lv2 = ((BlockEntity)entity).getPos();
        BlockPos lv3 = lv2.add(pos);
        for (BlockPos lv4 : BlockPos.iterate(lv3, lv3.add(size).add(-1, -1, -1))) {
            boolean bl5;
            BlockState lv5 = world.getBlockState(lv4);
            boolean bl = lv5.isAir();
            boolean bl2 = lv5.isOf(Blocks.STRUCTURE_VOID);
            boolean bl3 = lv5.isOf(Blocks.BARRIER);
            boolean bl4 = lv5.isOf(Blocks.LIGHT);
            boolean bl6 = bl5 = bl2 || bl3 || bl4;
            if (!bl && !bl5) continue;
            float f = bl ? 0.05f : 0.0f;
            double d = (float)(lv4.getX() - lv2.getX()) + 0.45f - f;
            double e = (float)(lv4.getY() - lv2.getY()) + 0.45f - f;
            double g = (float)(lv4.getZ() - lv2.getZ()) + 0.45f - f;
            double h = (float)(lv4.getX() - lv2.getX()) + 0.55f + f;
            double i = (float)(lv4.getY() - lv2.getY()) + 0.55f + f;
            double j = (float)(lv4.getZ() - lv2.getZ()) + 0.55f + f;
            if (bl) {
                VertexRendering.drawBox(matrices, lv, d, e, g, h, i, j, 0.5f, 0.5f, 1.0f, 1.0f, 0.5f, 0.5f, 1.0f);
                continue;
            }
            if (bl2) {
                VertexRendering.drawBox(matrices, lv, d, e, g, h, i, j, 1.0f, 0.75f, 0.75f, 1.0f, 1.0f, 0.75f, 0.75f);
                continue;
            }
            if (bl3) {
                VertexRendering.drawBox(matrices, lv, d, e, g, h, i, j, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f);
                continue;
            }
            if (!bl4) continue;
            VertexRendering.drawBox(matrices, lv, d, e, g, h, i, j, 1.0f, 1.0f, 0.0f, 1.0f, 1.0f, 1.0f, 0.0f);
        }
    }

    private void renderStructureVoids(T entity, BlockPos pos, Vec3i size, VertexConsumer vertexConsumer, MatrixStack matrices) {
        World lv = ((BlockEntity)entity).getWorld();
        if (lv == null) {
            return;
        }
        BlockPos lv2 = ((BlockEntity)entity).getPos();
        BitSetVoxelSet lv3 = new BitSetVoxelSet(size.getX(), size.getY(), size.getZ());
        for (BlockPos lv4 : BlockPos.iterate(pos, pos.add(size).add(-1, -1, -1))) {
            if (!lv.getBlockState(lv4).isOf(Blocks.STRUCTURE_VOID)) continue;
            ((VoxelSet)lv3).set(lv4.getX() - pos.getX(), lv4.getY() - pos.getY(), lv4.getZ() - pos.getZ());
        }
        lv3.forEachDirection((direction, x, y, z) -> {
            float f = 0.48f;
            float g = (float)(x + pos.getX() - lv2.getX()) + 0.5f - 0.48f;
            float h = (float)(y + pos.getY() - lv2.getY()) + 0.5f - 0.48f;
            float l = (float)(z + pos.getZ() - lv2.getZ()) + 0.5f - 0.48f;
            float m = (float)(x + pos.getX() - lv2.getX()) + 0.5f + 0.48f;
            float n = (float)(y + pos.getY() - lv2.getY()) + 0.5f + 0.48f;
            float o = (float)(z + pos.getZ() - lv2.getZ()) + 0.5f + 0.48f;
            VertexRendering.drawSide(matrices, vertexConsumer, direction, g, h, l, m, n, o, 0.75f, 0.75f, 1.0f, 0.2f);
        });
    }

    @Override
    public boolean rendersOutsideBoundingBox(T blockEntity) {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return 96;
    }
}

