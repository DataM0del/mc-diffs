/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Collection;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@Environment(value=EnvType.CLIENT)
@DeobfuscateClass
public interface RenderPass
extends AutoCloseable {
    public void setPipeline(RenderPipeline var1);

    public void bindSampler(String var1, GpuTexture var2);

    public void setUniform(String var1, int ... var2);

    public void setUniform(String var1, float ... var2);

    public void setUniform(String var1, Matrix4f var2);

    public void enableScissor(ScissorState var1);

    public void enableScissor(int var1, int var2, int var3, int var4);

    public void disableScissor();

    public void setVertexBuffer(int var1, GpuBuffer var2);

    public void setIndexBuffer(GpuBuffer var1, VertexFormat.IndexType var2);

    public void drawIndexed(int var1, int var2);

    public void drawMultipleIndexed(Collection<RenderObject> var1, @Nullable GpuBuffer var2, @Nullable VertexFormat.IndexType var3);

    public void draw(int var1, int var2);

    @Override
    public void close();

    @Environment(value=EnvType.CLIENT)
    public static interface UniformUploader {
        public void upload(String var1, float ... var2);
    }

    @Environment(value=EnvType.CLIENT)
    public record RenderObject(int slot, GpuBuffer vertexBuffer, @Nullable GpuBuffer indexBuffer, @Nullable VertexFormat.IndexType indexType, int firstIndex, int indexCount, @Nullable Consumer<UniformUploader> uniformUploaderConsumer) {
        public RenderObject(int slot, GpuBuffer vertexBuffer, GpuBuffer indexBuffer, VertexFormat.IndexType indexType, int firstIndex, int indexCount) {
            this(slot, vertexBuffer, indexBuffer, indexType, firstIndex, indexCount, null);
        }

        @Nullable
        public GpuBuffer indexBuffer() {
            return this.indexBuffer;
        }

        @Nullable
        public VertexFormat.IndexType indexType() {
            return this.indexType;
        }

        @Nullable
        public Consumer<UniformUploader> uniformUploaderConsumer() {
            return this.uniformUploaderConsumer;
        }
    }
}

