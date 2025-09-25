/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Collections;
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
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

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
    private final GpuBuffer vertexBuffer = RenderSystem.getDevice().createBuffer(() -> "World border vertex buffer", 40, 16 * VertexFormats.POSITION_TEXTURE.getVertexSize());
    private final RenderSystem.ShapeIndexBuffer indexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);

    private void refreshDirectionBuffer(WorldBorder border, double viewDistanceBlocks, double z, double x, float farPlaneDistance, float vMin, float vMax) {
        try (BufferAllocator lv = BufferAllocator.method_72201(VertexFormats.POSITION_TEXTURE.getVertexSize() * 4 * 4);){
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
            lv2.vertex(0.0f, -farPlaneDistance, (float)(m - n)).texture(t, vMin);
            lv2.vertex((float)(s - r), -farPlaneDistance, (float)(m - n)).texture(u + t, vMin);
            lv2.vertex((float)(s - r), farPlaneDistance, (float)(m - n)).texture(u + t, vMax);
            lv2.vertex(0.0f, farPlaneDistance, (float)(m - n)).texture(t, vMax);
            lv2.vertex(0.0f, -farPlaneDistance, 0.0f).texture(p, vMin);
            lv2.vertex(0.0f, -farPlaneDistance, (float)(o - n)).texture(q + p, vMin);
            lv2.vertex(0.0f, farPlaneDistance, (float)(o - n)).texture(q + p, vMax);
            lv2.vertex(0.0f, farPlaneDistance, 0.0f).texture(p, vMax);
            lv2.vertex((float)(s - r), -farPlaneDistance, 0.0f).texture(t, vMin);
            lv2.vertex(0.0f, -farPlaneDistance, 0.0f).texture(u + t, vMin);
            lv2.vertex(0.0f, farPlaneDistance, 0.0f).texture(u + t, vMax);
            lv2.vertex((float)(s - r), farPlaneDistance, 0.0f).texture(t, vMax);
            lv2.vertex((float)(k - r), -farPlaneDistance, (float)(o - n)).texture(p, vMin);
            lv2.vertex((float)(k - r), -farPlaneDistance, 0.0f).texture(q + p, vMin);
            lv2.vertex((float)(k - r), farPlaneDistance, 0.0f).texture(q + p, vMax);
            lv2.vertex((float)(k - r), farPlaneDistance, (float)(o - n)).texture(p, vMax);
            try (BuiltBuffer lv3 = lv2.end();){
                RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.vertexBuffer.slice(), lv3.getBuffer());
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
        GpuTextureView gpuTextureView2;
        GpuTextureView gpuTextureView;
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
        float r = (float)(Util.getMeasuringTimeMs() % 3000L) / 3000.0f;
        float s = (float)(-MathHelper.fractionalPart(cameraPos.y * 0.5));
        float t = s + m;
        if (this.shouldRefreshBuffers(border)) {
            this.refreshDirectionBuffer(border, viewDistanceBlocks, l, k, m, t, s);
        }
        TextureManager lv = MinecraftClient.getInstance().getTextureManager();
        AbstractTexture lv2 = lv.getTexture(FORCEFIELD);
        lv2.setUseMipmaps(false);
        RenderPipeline renderPipeline = RenderPipelines.RENDERTYPE_WORLD_BORDER;
        Framebuffer lv3 = MinecraftClient.getInstance().getFramebuffer();
        Framebuffer lv4 = MinecraftClient.getInstance().worldRenderer.getWeatherFramebuffer();
        if (lv4 != null) {
            gpuTextureView = lv4.getColorAttachmentView();
            gpuTextureView2 = lv4.getDepthAttachmentView();
        } else {
            gpuTextureView = lv3.getColorAttachmentView();
            gpuTextureView2 = lv3.getDepthAttachmentView();
        }
        GpuBuffer gpuBuffer = this.indexBuffer.getIndexBuffer(6);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), new Vector4f(o, p, q, (float)j), new Vector3f((float)(this.lastUploadedBoundWest - k), (float)(-cameraPos.y), (float)(this.lastUploadedBoundNorth - l)), new Matrix4f().translation(r, r, 0.0f), 0.0f);
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "World border", gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
            renderPass.setPipeline(renderPipeline);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setIndexBuffer(gpuBuffer, this.indexBuffer.getIndexType());
            renderPass.bindSampler("Sampler0", lv2.getGlTextureView());
            renderPass.setVertexBuffer(0, this.vertexBuffer);
            ArrayList arrayList = new ArrayList();
            for (WorldBorder.DistanceFromCamera lv5 : border.calculateDistancesFromCamera(k, l)) {
                if (!(lv5.distance() < viewDistanceBlocks)) continue;
                int u = lv5.direction().getHorizontalQuarterTurns();
                arrayList.add(new RenderPass.RenderObject(0, this.vertexBuffer, gpuBuffer, this.indexBuffer.getIndexType(), 6 * u, 6));
            }
            renderPass.drawMultipleIndexed(arrayList, null, null, Collections.emptyList(), this);
        }
    }

    public void markBuffersDirty() {
        this.forceRefreshBuffers = true;
    }

    private boolean shouldRefreshBuffers(WorldBorder border) {
        return this.forceRefreshBuffers || border.getBoundWest() != this.lastXMin || border.getBoundNorth() != this.lastZMin || border.getBoundEast() != this.lastXMax || border.getBoundSouth() != this.lastZMax;
    }
}

