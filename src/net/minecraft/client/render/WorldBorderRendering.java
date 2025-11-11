/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.render;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.TriState;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public class WorldBorderRendering {
    public static final Identifier FORCEFIELD = Identifier.ofVanilla("textures/misc/forcefield.png");
    private boolean forceRefreshBuffers = true;
    private double lastUploadedBoundWest;
    private double lastUploadedBoundNorth;
    private double lastXMin;
    private double lastXMax;
    private double lastZMin;
    private double lastZMax;
    private final GpuBuffer vertexBuffer = RenderSystem.getDevice().createBuffer(() -> "World border vertex buffer", BufferType.VERTICES, BufferUsage.DYNAMIC_WRITE, 16 * VertexFormats.POSITION_TEXTURE.getVertexSize());
    private final RenderSystem.ShapeIndexBuffer indexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);

    private void refreshDirectionBuffer(WorldBorder border, double viewDistanceBlocks, double z, double x, float farPlaneDistance, float h, float i) {
        try (BufferAllocator lv = new BufferAllocator(VertexFormats.POSITION_TEXTURE.getVertexSize() * 4);){
            double j = border.getBoundWest();
            double k = border.getBoundEast();
            double l = border.getBoundNorth();
            double m = border.getBoundSouth();
            double n = Math.max((double)MathHelper.floor(z - viewDistanceBlocks), l);
            double o = Math.min((double)MathHelper.ceil(z + viewDistanceBlocks), m);
            float p = (float)(MathHelper.floor(n) & 1) * 0.5f;
            float q = (float)(o - n) / 2.0f;
            double r = Math.max((double)MathHelper.floor(x - viewDistanceBlocks), j);
            double s = Math.min((double)MathHelper.ceil(x + viewDistanceBlocks), k);
            float t = (float)(MathHelper.floor(r) & 1) * 0.5f;
            float u = (float)(s - r) / 2.0f;
            BufferBuilder lv2 = new BufferBuilder(lv, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            lv2.vertex(0.0f, -farPlaneDistance, (float)(m - n)).texture(t, h);
            lv2.vertex((float)(s - r), -farPlaneDistance, (float)(m - n)).texture(u + t, h);
            lv2.vertex((float)(s - r), farPlaneDistance, (float)(m - n)).texture(u + t, i);
            lv2.vertex(0.0f, farPlaneDistance, (float)(m - n)).texture(t, i);
            lv2.vertex(0.0f, -farPlaneDistance, 0.0f).texture(p, h);
            lv2.vertex(0.0f, -farPlaneDistance, (float)(o - n)).texture(q + p, h);
            lv2.vertex(0.0f, farPlaneDistance, (float)(o - n)).texture(q + p, i);
            lv2.vertex(0.0f, farPlaneDistance, 0.0f).texture(p, i);
            lv2.vertex((float)(s - r), -farPlaneDistance, 0.0f).texture(t, h);
            lv2.vertex(0.0f, -farPlaneDistance, 0.0f).texture(u + t, h);
            lv2.vertex(0.0f, farPlaneDistance, 0.0f).texture(u + t, i);
            lv2.vertex((float)(s - r), farPlaneDistance, 0.0f).texture(t, i);
            lv2.vertex((float)(k - r), -farPlaneDistance, (float)(o - n)).texture(p, h);
            lv2.vertex((float)(k - r), -farPlaneDistance, 0.0f).texture(q + p, h);
            lv2.vertex((float)(k - r), farPlaneDistance, 0.0f).texture(q + p, i);
            lv2.vertex((float)(k - r), farPlaneDistance, (float)(o - n)).texture(p, i);
            try (BuiltBuffer lv3 = lv2.end();){
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.vertexBuffer, lv3.getBuffer(), 0);
            }
            this.lastXMin = j;
            this.lastXMax = k;
            this.lastZMin = l;
            this.lastZMax = m;
            this.lastUploadedBoundWest = r;
            this.lastUploadedBoundNorth = n;
            this.forceRefreshBuffers = false;
        }
    }

    public void render(WorldBorder border, Vec3d cameraPos, double viewDistanceBlocks, double farPlaneDistance) {
        GpuTexture gpuTexture2;
        GpuTexture gpuTexture;
        double f = border.getBoundWest();
        double g = border.getBoundEast();
        double h = border.getBoundNorth();
        double i = border.getBoundSouth();
        if (cameraPos.x < g - viewDistanceBlocks && cameraPos.x > f + viewDistanceBlocks && cameraPos.z < i - viewDistanceBlocks && cameraPos.z > h + viewDistanceBlocks || cameraPos.x < f - viewDistanceBlocks || cameraPos.x > g + viewDistanceBlocks || cameraPos.z < h - viewDistanceBlocks || cameraPos.z > i + viewDistanceBlocks) {
            return;
        }
        double j = 1.0 - border.getDistanceInsideBorder(cameraPos.x, cameraPos.z) / viewDistanceBlocks;
        j = Math.pow(j, 4.0);
        j = MathHelper.clamp(j, 0.0, 1.0);
        double k = cameraPos.x;
        double l = cameraPos.z;
        float m = (float)farPlaneDistance;
        int n = border.getStage().getColor();
        float o = (float)ColorHelper.getRed(n) / 255.0f;
        float p = (float)ColorHelper.getGreen(n) / 255.0f;
        float q = (float)ColorHelper.getBlue(n) / 255.0f;
        RenderSystem.setShaderColor(o, p, q, (float)j);
        float r = (float)(Util.getMeasuringTimeMs() % 3000L) / 3000.0f;
        RenderSystem.setTextureMatrix(new Matrix4f().translation(r, r, 0.0f));
        float s = (float)(-MathHelper.fractionalPart(cameraPos.y * 0.5));
        float t = s + m;
        if (this.shouldRefreshBuffers(border)) {
            this.refreshDirectionBuffer(border, viewDistanceBlocks, l, k, m, t, s);
        }
        RenderSystem.setModelOffset((float)(this.lastUploadedBoundWest - k), (float)(-cameraPos.y), (float)(this.lastUploadedBoundNorth - l));
        TextureManager lv = MinecraftClient.getInstance().getTextureManager();
        AbstractTexture lv2 = lv.getTexture(FORCEFIELD);
        lv2.setFilter(TriState.FALSE, false);
        RenderPipeline renderPipeline = RenderPipelines.RENDERTYPE_WORLD_BORDER;
        Framebuffer lv3 = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer lv4 = MinecraftClient.getInstance().worldRenderer.getWeatherFramebuffer();
        if (lv4 != null) {
            gpuTexture = lv4.getColorAttachment();
            gpuTexture2 = lv4.getDepthAttachment();
        } else {
            gpuTexture = lv3.getColorAttachment();
            gpuTexture2 = lv3.getDepthAttachment();
        }
        GpuBuffer gpuBuffer = this.indexBuffer.getIndexBuffer(6);
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty());){
            renderPass.setPipeline(renderPipeline);
            renderPass.setIndexBuffer(gpuBuffer, this.indexBuffer.getIndexType());
            renderPass.bindSampler("Sampler0", lv2.getGlTexture());
            renderPass.setVertexBuffer(0, this.vertexBuffer);
            ArrayList<RenderPass.RenderObject> arrayList = new ArrayList<RenderPass.RenderObject>();
            for (WorldBorder.DistanceFromCamera lv5 : border.calculateDistancesFromCamera(k, l)) {
                if (!(lv5.distance() < viewDistanceBlocks)) continue;
                int u = lv5.direction().getHorizontalQuarterTurns();
                arrayList.add(new RenderPass.RenderObject(0, this.vertexBuffer, gpuBuffer, this.indexBuffer.getIndexType(), 6 * u, 6));
            }
            renderPass.drawMultipleIndexed(arrayList, null, null);
        }
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.resetTextureMatrix();
        RenderSystem.resetModelOffset();
    }

    public void markBuffersDirty() {
        this.forceRefreshBuffers = true;
    }

    private boolean shouldRefreshBuffers(WorldBorder border) {
        return this.forceRefreshBuffers || border.getBoundWest() != this.lastXMin || border.getBoundNorth() != this.lastZMin || border.getBoundEast() != this.lastXMax || border.getBoundSouth() != this.lastZMax;
    }
}

