/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.CompiledRenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.ShaderType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.jetbrains.annotations.Nullable;

@Environment(value=EnvType.CLIENT)
@DeobfuscateClass
public interface GpuDevice {
    public CommandEncoder createCommandEncoder();

    public GpuTexture createTexture(@Nullable Supplier<String> var1, TextureFormat var2, int var3, int var4, int var5);

    public GpuTexture createTexture(@Nullable String var1, TextureFormat var2, int var3, int var4, int var5);

    public GpuBuffer createBuffer(@Nullable Supplier<String> var1, BufferType var2, BufferUsage var3, int var4);

    public GpuBuffer createBuffer(@Nullable Supplier<String> var1, BufferType var2, BufferUsage var3, ByteBuffer var4);

    public String getImplementationInformation();

    public List<String> getLastDebugMessages();

    public boolean isDebuggingEnabled();

    public String getVendor();

    public String getBackendName();

    public String getVersion();

    public String getRenderer();

    public int getMaxTextureSize();

    default public CompiledRenderPipeline precompilePipeline(RenderPipeline pipeline) {
        return this.precompilePipeline(pipeline, null);
    }

    public CompiledRenderPipeline precompilePipeline(RenderPipeline var1, @Nullable BiFunction<Identifier, ShaderType, String> var2);

    public void clearPipelineCache();

    public List<String> getEnabledExtensions();

    public void close();
}

