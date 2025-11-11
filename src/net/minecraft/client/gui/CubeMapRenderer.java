/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gui;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

@Environment(value=EnvType.CLIENT)
public class CubeMapRenderer {
    private static final int FACES_COUNT = 6;
    @Nullable
    private GpuBuffer buffer = null;
    private final List<Identifier> faces = IntStream.range(0, 6).mapToObj(face -> faces.withPath(faces.getPath() + "_" + face + ".png")).toList();

    public CubeMapRenderer(Identifier faces) {
    }

    public void draw(MinecraftClient client, float x, float y, float alpha) {
        if (this.buffer == null) {
            this.upload();
        }
        Matrix4f matrix4f = new Matrix4f().setPerspective(1.4835298f, (float)client.getWindow().getFramebufferWidth() / (float)client.getWindow().getFramebufferHeight(), 0.05f, 10.0f);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(matrix4f, ProjectionType.PERSPECTIVE);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotationX((float)Math.PI);
        int i = 2;
        RenderPipeline renderPipeline = RenderPipelines.POSITION_TEX_PANORAMA;
        Framebuffer lv = MinecraftClient.getInstance().getFramebuffer();
        GpuTexture gpuTexture = lv.getColorAttachment();
        GpuTexture gpuTexture2 = lv.getDepthAttachment();
        RenderSystem.ShapeIndexBuffer lv2 = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
        GpuBuffer gpuBuffer = lv2.getIndexBuffer(36);
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty());){
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, this.buffer);
            renderPass.setIndexBuffer(gpuBuffer, lv2.getIndexType());
            for (int j = 0; j < 4; ++j) {
                matrix4fStack.pushMatrix();
                float k = ((float)(j % 2) / 2.0f - 0.5f) / 256.0f;
                float l = ((float)(j / 2) / 2.0f - 0.5f) / 256.0f;
                float m = 0.0f;
                matrix4fStack.translate(k, l, 0.0f);
                matrix4fStack.rotateX(x * ((float)Math.PI / 180));
                matrix4fStack.rotateY(y * ((float)Math.PI / 180));
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha / (float)(j + 1));
                for (int n = 0; n < 6; ++n) {
                    renderPass.bindSampler("Sampler0", client.getTextureManager().getTexture(this.faces.get(n)).getGlTexture());
                    renderPass.drawIndexed(6 * n, 6);
                }
                matrix4fStack.popMatrix();
            }
        }
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.restoreProjectionMatrix();
        matrix4fStack.popMatrix();
    }

    private void upload() {
        this.buffer = RenderSystem.getDevice().createBuffer(() -> "Cube map vertex buffer", BufferType.VERTICES, BufferUsage.DYNAMIC_WRITE, 24 * VertexFormats.POSITION_TEXTURE.getVertexSize());
        try (BufferAllocator lv = new BufferAllocator(VertexFormats.POSITION_TEXTURE.getVertexSize() * 4);){
            BufferBuilder lv2 = new BufferBuilder(lv, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
            lv2.vertex(-1.0f, -1.0f, 1.0f).texture(0.0f, 0.0f);
            lv2.vertex(-1.0f, 1.0f, 1.0f).texture(0.0f, 1.0f);
            lv2.vertex(1.0f, 1.0f, 1.0f).texture(1.0f, 1.0f);
            lv2.vertex(1.0f, -1.0f, 1.0f).texture(1.0f, 0.0f);
            lv2.vertex(1.0f, -1.0f, 1.0f).texture(0.0f, 0.0f);
            lv2.vertex(1.0f, 1.0f, 1.0f).texture(0.0f, 1.0f);
            lv2.vertex(1.0f, 1.0f, -1.0f).texture(1.0f, 1.0f);
            lv2.vertex(1.0f, -1.0f, -1.0f).texture(1.0f, 0.0f);
            lv2.vertex(1.0f, -1.0f, -1.0f).texture(0.0f, 0.0f);
            lv2.vertex(1.0f, 1.0f, -1.0f).texture(0.0f, 1.0f);
            lv2.vertex(-1.0f, 1.0f, -1.0f).texture(1.0f, 1.0f);
            lv2.vertex(-1.0f, -1.0f, -1.0f).texture(1.0f, 0.0f);
            lv2.vertex(-1.0f, -1.0f, -1.0f).texture(0.0f, 0.0f);
            lv2.vertex(-1.0f, 1.0f, -1.0f).texture(0.0f, 1.0f);
            lv2.vertex(-1.0f, 1.0f, 1.0f).texture(1.0f, 1.0f);
            lv2.vertex(-1.0f, -1.0f, 1.0f).texture(1.0f, 0.0f);
            lv2.vertex(-1.0f, -1.0f, -1.0f).texture(0.0f, 0.0f);
            lv2.vertex(-1.0f, -1.0f, 1.0f).texture(0.0f, 1.0f);
            lv2.vertex(1.0f, -1.0f, 1.0f).texture(1.0f, 1.0f);
            lv2.vertex(1.0f, -1.0f, -1.0f).texture(1.0f, 0.0f);
            lv2.vertex(-1.0f, 1.0f, 1.0f).texture(0.0f, 0.0f);
            lv2.vertex(-1.0f, 1.0f, -1.0f).texture(0.0f, 1.0f);
            lv2.vertex(1.0f, 1.0f, -1.0f).texture(1.0f, 1.0f);
            lv2.vertex(1.0f, 1.0f, 1.0f).texture(1.0f, 0.0f);
            try (BuiltBuffer lv3 = lv2.end();){
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                commandEncoder.writeToBuffer(this.buffer, lv3.getBuffer(), 0);
            }
        }
    }

    public void registerTextures(TextureManager textureManager) {
        for (Identifier lv : this.faces) {
            textureManager.registerTexture(lv);
        }
    }
}

