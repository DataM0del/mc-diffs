/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 */
package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTexture;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.jetbrains.annotations.Nullable;

@Environment(value=EnvType.CLIENT)
@DeobfuscateClass
public interface CommandEncoder {
    public RenderPass createRenderPass(GpuTexture var1, OptionalInt var2);

    public RenderPass createRenderPass(GpuTexture var1, OptionalInt var2, @Nullable GpuTexture var3, OptionalDouble var4);

    public void clearColorTexture(GpuTexture var1, int var2);

    public void clearColorAndDepthTextures(GpuTexture var1, int var2, GpuTexture var3, double var4);

    public void clearDepthTexture(GpuTexture var1, double var2);

    public void writeToBuffer(GpuBuffer var1, ByteBuffer var2, int var3);

    public GpuBuffer.ReadView readBuffer(GpuBuffer var1);

    public GpuBuffer.ReadView readBuffer(GpuBuffer var1, int var2, int var3);

    public void writeToTexture(GpuTexture var1, NativeImage var2);

    public void writeToTexture(GpuTexture var1, NativeImage var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9);

    public void writeToTexture(GpuTexture var1, IntBuffer var2, NativeImage.Format var3, int var4, int var5, int var6, int var7, int var8);

    public void copyTextureToBuffer(GpuTexture var1, GpuBuffer var2, int var3, Runnable var4, int var5);

    public void copyTextureToBuffer(GpuTexture var1, GpuBuffer var2, int var3, Runnable var4, int var5, int var6, int var7, int var8, int var9);

    public void copyTextureToTexture(GpuTexture var1, GpuTexture var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9);

    public void presentTexture(GpuTexture var1);
}

