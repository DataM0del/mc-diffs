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
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public class SkyRendering
implements AutoCloseable {
    private static final Identifier SUN_TEXTURE = Identifier.ofVanilla("textures/environment/sun.png");
    private static final Identifier MOON_PHASES_TEXTURE = Identifier.ofVanilla("textures/environment/moon_phases.png");
    public static final Identifier END_SKY_TEXTURE = Identifier.ofVanilla("textures/environment/end_sky.png");
    private static final float field_53144 = 512.0f;
    private static final int field_57932 = 10;
    private static final int field_57933 = 1500;
    private static final int field_57934 = 6;
    private final GpuBuffer starVertexBuffer;
    private final RenderSystem.ShapeIndexBuffer indexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
    private final GpuBuffer topSkyVertexBuffer;
    private final GpuBuffer bottomSkyVertexBuffer;
    private final GpuBuffer endSkyVertexBuffer;
    private int starIndexCount;

    public SkyRendering() {
        this.starVertexBuffer = this.createStars();
        this.endSkyVertexBuffer = SkyRendering.createEndSky();
        try (BufferAllocator lv = BufferAllocator.method_72201(10 * VertexFormats.POSITION.getVertexSize());){
            BufferBuilder lv2 = new BufferBuilder(lv, VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION);
            this.createSky(lv2, 16.0f);
            try (BuiltBuffer lv3 = lv2.end();){
                this.topSkyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "Top sky vertex buffer", 32, lv3.getBuffer());
            }
            lv2 = new BufferBuilder(lv, VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION);
            this.createSky(lv2, -16.0f);
            lv3 = lv2.end();
            try {
                this.bottomSkyVertexBuffer = RenderSystem.getDevice().createBuffer(() -> "Bottom sky vertex buffer", 32, lv3.getBuffer());
            } finally {
                if (lv3 != null) {
                    lv3.close();
                }
            }
        }
    }

    private GpuBuffer createStars() {
        Random lv = Random.create(10842L);
        float f = 100.0f;
        try (BufferAllocator lv2 = BufferAllocator.method_72201(VertexFormats.POSITION.getVertexSize() * 1500 * 4);){
            BufferBuilder lv3 = new BufferBuilder(lv2, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
            for (int i = 0; i < 1500; ++i) {
                float g = lv.nextFloat() * 2.0f - 1.0f;
                float h = lv.nextFloat() * 2.0f - 1.0f;
                float j = lv.nextFloat() * 2.0f - 1.0f;
                float k = 0.15f + lv.nextFloat() * 0.1f;
                float l = MathHelper.magnitude(g, h, j);
                if (l <= 0.010000001f || l >= 1.0f) continue;
                Vector3f vector3f = new Vector3f(g, h, j).normalize(100.0f);
                float m = (float)(lv.nextDouble() * 3.1415927410125732 * 2.0);
                Matrix3f matrix3f = new Matrix3f().rotateTowards(new Vector3f(vector3f).negate(), new Vector3f(0.0f, 1.0f, 0.0f)).rotateZ(-m);
                lv3.vertex(new Vector3f(k, -k, 0.0f).mul(matrix3f).add(vector3f));
                lv3.vertex(new Vector3f(k, k, 0.0f).mul(matrix3f).add(vector3f));
                lv3.vertex(new Vector3f(-k, k, 0.0f).mul(matrix3f).add(vector3f));
                lv3.vertex(new Vector3f(-k, -k, 0.0f).mul(matrix3f).add(vector3f));
            }
            BuiltBuffer lv4 = lv3.end();
            try {
                this.starIndexCount = lv4.getDrawParameters().indexCount();
                GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Stars vertex buffer", 40, lv4.getBuffer());
                if (lv4 != null) {
                    lv4.close();
                }
                return gpuBuffer;
            } catch (Throwable throwable) {
                if (lv4 != null) {
                    try {
                        lv4.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }
                throw throwable;
            }
        }
    }

    private void createSky(VertexConsumer vertexConsumer, float height) {
        float g = Math.signum(height) * 512.0f;
        vertexConsumer.vertex(0.0f, height, 0.0f);
        for (int i = -180; i <= 180; i += 45) {
            vertexConsumer.vertex(g * MathHelper.cos((float)i * ((float)Math.PI / 180)), height, 512.0f * MathHelper.sin((float)i * ((float)Math.PI / 180)));
        }
    }

    public void renderTopSky(float red, float green, float blue) {
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), new Vector4f(red, green, blue, 1.0f), new Vector3f(), new Matrix4f(), 0.0f);
        GpuTextureView gpuTextureView = MinecraftClient.getInstance().getFramebuffer().getColorAttachmentView();
        GpuTextureView gpuTextureView2 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachmentView();
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sky disc", gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
            renderPass.setPipeline(RenderPipelines.POSITION_SKY);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setVertexBuffer(0, this.topSkyVertexBuffer);
            renderPass.draw(0, 10);
        }
    }

    public void renderSkyDark() {
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.translate(0.0f, 12.0f, 0.0f);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(matrix4fStack, new Vector4f(0.0f, 0.0f, 0.0f, 1.0f), new Vector3f(), new Matrix4f(), 0.0f);
        GpuTextureView gpuTextureView = MinecraftClient.getInstance().getFramebuffer().getColorAttachmentView();
        GpuTextureView gpuTextureView2 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachmentView();
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Sky dark", gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
            renderPass.setPipeline(RenderPipelines.POSITION_SKY);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setVertexBuffer(0, this.bottomSkyVertexBuffer);
            renderPass.draw(0, 10);
        }
        matrix4fStack.popMatrix();
    }

    public void renderCelestialBodies(MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, float rot, int phase, float alpha, float starBrightness) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rot * 360.0f));
        this.renderSun(alpha, vertexConsumers, matrices);
        this.renderMoon(phase, alpha, vertexConsumers, matrices);
        vertexConsumers.draw();
        if (starBrightness > 0.0f) {
            this.renderStars(starBrightness, matrices);
        }
        matrices.pop();
    }

    private void renderSun(float alpha, VertexConsumerProvider vertexConsumers, MatrixStack matrices) {
        float g = 30.0f;
        float h = 100.0f;
        VertexConsumer lv = vertexConsumers.getBuffer(RenderLayer.getCelestial(SUN_TEXTURE));
        int i = ColorHelper.getWhite(alpha);
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        lv.vertex(matrix4f, -30.0f, 100.0f, -30.0f).texture(0.0f, 0.0f).color(i);
        lv.vertex(matrix4f, 30.0f, 100.0f, -30.0f).texture(1.0f, 0.0f).color(i);
        lv.vertex(matrix4f, 30.0f, 100.0f, 30.0f).texture(1.0f, 1.0f).color(i);
        lv.vertex(matrix4f, -30.0f, 100.0f, 30.0f).texture(0.0f, 1.0f).color(i);
    }

    private void renderMoon(int phase, float alpha, VertexConsumerProvider vertexConsumers, MatrixStack matrices) {
        float g = 20.0f;
        int j = phase % 4;
        int k = phase / 4 % 2;
        float h = (float)(j + 0) / 4.0f;
        float l = (float)(k + 0) / 2.0f;
        float m = (float)(j + 1) / 4.0f;
        float n = (float)(k + 1) / 2.0f;
        float o = 100.0f;
        VertexConsumer lv = vertexConsumers.getBuffer(RenderLayer.getCelestial(MOON_PHASES_TEXTURE));
        int p = ColorHelper.getWhite(alpha);
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        lv.vertex(matrix4f, -20.0f, -100.0f, 20.0f).texture(m, n).color(p);
        lv.vertex(matrix4f, 20.0f, -100.0f, 20.0f).texture(h, n).color(p);
        lv.vertex(matrix4f, 20.0f, -100.0f, -20.0f).texture(h, l).color(p);
        lv.vertex(matrix4f, -20.0f, -100.0f, -20.0f).texture(m, l).color(p);
    }

    private void renderStars(float brightness, MatrixStack matrices) {
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.mul(matrices.peek().getPositionMatrix());
        RenderPipeline renderPipeline = RenderPipelines.POSITION_STARS;
        GpuTextureView gpuTextureView = MinecraftClient.getInstance().getFramebuffer().getColorAttachmentView();
        GpuTextureView gpuTextureView2 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachmentView();
        GpuBuffer gpuBuffer = this.indexBuffer.getIndexBuffer(this.starIndexCount);
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(matrix4fStack, new Vector4f(brightness, brightness, brightness, brightness), new Vector3f(), new Matrix4f(), 0.0f);
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Stars", gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
            renderPass.setPipeline(renderPipeline);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.setVertexBuffer(0, this.starVertexBuffer);
            renderPass.setIndexBuffer(gpuBuffer, this.indexBuffer.getIndexType());
            renderPass.drawIndexed(0, 0, this.starIndexCount, 1);
        }
        matrix4fStack.popMatrix();
    }

    public void renderGlowingSky(MatrixStack matrices, VertexConsumerProvider.Immediate vertexConsumers, float angleRadians, int color) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
        float g = MathHelper.sin(angleRadians) < 0.0f ? 180.0f : 0.0f;
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(g));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90.0f));
        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        VertexConsumer lv = vertexConsumers.getBuffer(RenderLayer.getSunriseSunset());
        float h = ColorHelper.getAlphaFloat(color);
        lv.vertex(matrix4f, 0.0f, 100.0f, 0.0f).color(color);
        int j = ColorHelper.zeroAlpha(color);
        int k = 16;
        for (int l = 0; l <= 16; ++l) {
            float m = (float)l * ((float)Math.PI * 2) / 16.0f;
            float n = MathHelper.sin(m);
            float o = MathHelper.cos(m);
            lv.vertex(matrix4f, n * 120.0f, o * 120.0f, -o * 40.0f * h).color(j);
        }
        matrices.pop();
    }

    private static GpuBuffer createEndSky() {
        try (BufferAllocator lv = BufferAllocator.method_72201(24 * VertexFormats.POSITION_TEXTURE_COLOR.getVertexSize());){
            BufferBuilder lv2 = new BufferBuilder(lv, VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = 0; i < 6; ++i) {
                Matrix4f matrix4f = new Matrix4f();
                switch (i) {
                    case 1: {
                        matrix4f.rotationX(1.5707964f);
                        break;
                    }
                    case 2: {
                        matrix4f.rotationX(-1.5707964f);
                        break;
                    }
                    case 3: {
                        matrix4f.rotationX((float)Math.PI);
                        break;
                    }
                    case 4: {
                        matrix4f.rotationZ(1.5707964f);
                        break;
                    }
                    case 5: {
                        matrix4f.rotationZ(-1.5707964f);
                    }
                }
                lv2.vertex(matrix4f, -100.0f, -100.0f, -100.0f).texture(0.0f, 0.0f).color(-14145496);
                lv2.vertex(matrix4f, -100.0f, -100.0f, 100.0f).texture(0.0f, 16.0f).color(-14145496);
                lv2.vertex(matrix4f, 100.0f, -100.0f, 100.0f).texture(16.0f, 16.0f).color(-14145496);
                lv2.vertex(matrix4f, 100.0f, -100.0f, -100.0f).texture(16.0f, 0.0f).color(-14145496);
            }
            BuiltBuffer lv3 = lv2.end();
            try {
                GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "End sky vertex buffer", 40, lv3.getBuffer());
                if (lv3 != null) {
                    lv3.close();
                }
                return gpuBuffer;
            } catch (Throwable throwable) {
                if (lv3 != null) {
                    try {
                        lv3.close();
                    } catch (Throwable throwable2) {
                        throwable.addSuppressed(throwable2);
                    }
                }
                throw throwable;
            }
        }
    }

    public void renderEndSky() {
        TextureManager lv = MinecraftClient.getInstance().getTextureManager();
        AbstractTexture lv2 = lv.getTexture(END_SKY_TEXTURE);
        lv2.setUseMipmaps(false);
        RenderSystem.ShapeIndexBuffer lv3 = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
        GpuBuffer gpuBuffer = lv3.getIndexBuffer(36);
        GpuTextureView gpuTextureView = MinecraftClient.getInstance().getFramebuffer().getColorAttachmentView();
        GpuTextureView gpuTextureView2 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachmentView();
        GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), new Vector4f(1.0f, 1.0f, 1.0f, 1.0f), new Vector3f(), new Matrix4f(), 0.0f);
        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "End sky", gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty());){
            renderPass.setPipeline(RenderPipelines.POSITION_TEX_COLOR_END_SKY);
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
            renderPass.bindSampler("Sampler0", lv2.getGlTextureView());
            renderPass.setVertexBuffer(0, this.endSkyVertexBuffer);
            renderPass.setIndexBuffer(gpuBuffer, lv3.getIndexType());
            renderPass.drawIndexed(0, 0, 36, 1);
        }
    }

    @Override
    public void close() {
        this.starVertexBuffer.close();
        this.topSkyVertexBuffer.close();
        this.bottomSkyVertexBuffer.close();
        this.endSkyVertexBuffer.close();
    }
}

