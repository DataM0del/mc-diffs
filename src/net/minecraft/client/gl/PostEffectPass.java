/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.FramePass;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.Handle;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
public class PostEffectPass {
    private final String id;
    private final RenderPipeline pipeline;
    private final Identifier outputTargetId;
    private final List<PostEffectPipeline.Uniform> uniforms;
    private final List<Sampler> samplers = new ArrayList<Sampler>();

    public PostEffectPass(RenderPipeline pipeline, Identifier outputTargetId, List<PostEffectPipeline.Uniform> uniforms) {
        this.pipeline = pipeline;
        this.id = pipeline.getLocation().toString();
        this.outputTargetId = outputTargetId;
        this.uniforms = uniforms;
    }

    public void addSampler(Sampler sampler) {
        this.samplers.add(sampler);
    }

    public void render(FrameGraphBuilder builder, Map<Identifier, Handle<Framebuffer>> handles, Matrix4f viewMatrix, @Nullable Consumer<RenderPass> additionalUniformsSetter) {
        FramePass lv = builder.createPass(this.id);
        for (Sampler lv2 : this.samplers) {
            lv2.preRender(lv, handles);
        }
        Handle lv3 = handles.computeIfPresent(this.outputTargetId, (id, handle) -> lv.transfer(handle));
        if (lv3 == null) {
            throw new IllegalStateException("Missing handle for target " + String.valueOf(this.outputTargetId));
        }
        lv.setRenderer(() -> {
            Framebuffer lv = (Framebuffer)lv3.get();
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(viewMatrix, ProjectionType.ORTHOGRAPHIC);
            GpuBuffer gpuBuffer = RenderSystem.getQuadVertexBuffer();
            RenderSystem.ShapeIndexBuffer lv2 = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
            GpuBuffer gpuBuffer2 = lv2.getIndexBuffer(6);
            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(lv.getColorAttachment(), OptionalInt.empty(), lv.useDepthAttachment ? lv.getDepthAttachment() : null, OptionalDouble.empty());){
                renderPass.setPipeline(this.pipeline);
                renderPass.setUniform("OutSize", new float[]{lv.textureWidth, lv.textureHeight});
                renderPass.setVertexBuffer(0, gpuBuffer);
                renderPass.setIndexBuffer(gpuBuffer2, lv2.getIndexType());
                for (Sampler lv3 : this.samplers) {
                    lv3.bindSampler(renderPass, handles);
                }
                if (additionalUniformsSetter != null) {
                    additionalUniformsSetter.accept(renderPass);
                }
                for (PostEffectPipeline.Uniform lv4 : this.uniforms) {
                    lv4.apply(renderPass);
                }
                renderPass.drawIndexed(0, 6);
            }
            RenderSystem.restoreProjectionMatrix();
            for (Sampler lv5 : this.samplers) {
                lv5.postRender(handles);
            }
        });
    }

    @Environment(value=EnvType.CLIENT)
    public static interface Sampler {
        public void preRender(FramePass var1, Map<Identifier, Handle<Framebuffer>> var2);

        public void bindSampler(RenderPass var1, Map<Identifier, Handle<Framebuffer>> var2);

        default public void postRender(Map<Identifier, Handle<Framebuffer>> internalTargets) {
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record TargetSampler(String samplerName, Identifier targetId, boolean depthBuffer, boolean bilinear) implements Sampler
    {
        private Handle<Framebuffer> getTarget(Map<Identifier, Handle<Framebuffer>> internalTargets) {
            Handle<Framebuffer> lv = internalTargets.get(this.targetId);
            if (lv == null) {
                throw new IllegalStateException("Missing handle for target " + String.valueOf(this.targetId));
            }
            return lv;
        }

        @Override
        public void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            pass.dependsOn(this.getTarget(internalTargets));
        }

        @Override
        public void bindSampler(RenderPass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            GpuTexture gpuTexture;
            Handle<Framebuffer> lv = this.getTarget(internalTargets);
            Framebuffer lv2 = lv.get();
            lv2.setFilter(this.bilinear ? FilterMode.LINEAR : FilterMode.NEAREST);
            GpuTexture gpuTexture2 = gpuTexture = this.depthBuffer ? lv2.getDepthAttachment() : lv2.getColorAttachment();
            if (gpuTexture == null) {
                throw new IllegalStateException("Missing " + (this.depthBuffer ? "depth" : "color") + "texture for target " + String.valueOf(this.targetId));
            }
            pass.bindSampler(this.samplerName + "Sampler", gpuTexture);
            pass.setUniform(this.samplerName + "Size", new float[]{lv2.textureWidth, lv2.textureHeight});
        }

        @Override
        public void postRender(Map<Identifier, Handle<Framebuffer>> internalTargets) {
            if (this.bilinear) {
                this.getTarget(internalTargets).get().setFilter(FilterMode.NEAREST);
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record TextureSampler(String samplerName, AbstractTexture texture, int width, int height) implements Sampler
    {
        @Override
        public void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
        }

        @Override
        public void bindSampler(RenderPass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            pass.bindSampler(this.samplerName + "Sampler", this.texture.getGlTexture());
            pass.setUniform(this.samplerName + "Size", new float[]{this.width, this.height});
        }
    }
}

