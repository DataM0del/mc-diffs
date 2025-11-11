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
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.block.entity.StructureBlockBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public class TestInstanceBlockEntityRenderer
implements BlockEntityRenderer<TestInstanceBlockEntity> {
    private final BeaconBlockEntityRenderer<TestInstanceBlockEntity> beaconBlockEntityRenderer;
    private final StructureBlockBlockEntityRenderer<TestInstanceBlockEntity> structureBlockBlockEntityRenderer;

    public TestInstanceBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.beaconBlockEntityRenderer = new BeaconBlockEntityRenderer(context);
        this.structureBlockBlockEntityRenderer = new StructureBlockBlockEntityRenderer(context);
    }

    @Override
    public void render(TestInstanceBlockEntity arg, float f, MatrixStack arg2, VertexConsumerProvider arg3, int i, int j, Vec3d arg4) {
        this.beaconBlockEntityRenderer.render(arg, f, arg2, arg3, i, j, arg4);
        this.structureBlockBlockEntityRenderer.render(arg, f, arg2, arg3, i, j, arg4);
    }

    @Override
    public boolean rendersOutsideBoundingBox(TestInstanceBlockEntity arg) {
        return this.beaconBlockEntityRenderer.rendersOutsideBoundingBox(arg) || this.structureBlockBlockEntityRenderer.rendersOutsideBoundingBox(arg);
    }

    @Override
    public int getRenderDistance() {
        return Math.max(this.beaconBlockEntityRenderer.getRenderDistance(), this.structureBlockBlockEntityRenderer.getRenderDistance());
    }

    @Override
    public boolean isInRenderDistance(TestInstanceBlockEntity arg, Vec3d arg2) {
        return this.beaconBlockEntityRenderer.isInRenderDistance(arg, arg2) || this.structureBlockBlockEntityRenderer.isInRenderDistance(arg, arg2);
    }
}

